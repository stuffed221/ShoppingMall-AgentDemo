package com.xs.ai.controller;

import com.xs.ai.Entity.User;
import com.xs.ai.Service.UserService;
import com.xs.ai.services.MallTools;
import com.xs.ai.services.MyLoggingAdvisor;
import org.springaicommunity.agent.tools.*;
import org.springaicommunity.agent.utils.AgentEnvironment;
import org.springaicommunity.agent.utils.CommandLineQuestionHandler;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.ToolCallAdvisor;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Developer
 * @version 1.0
 * @description: 灯笼鱼商城 AI 智能购物助手
 */
@RestController
@CrossOrigin
public class OpenAiController {

    private final ChatClient chatClient;

    @Autowired
    private UserService userService;

    public OpenAiController(
                            ChatMemory chatMemory,
                            // 内部 tools(商城)
                            MallTools mallTools,
                            // 外部 mcp tools
                            ToolCallbackProvider mcpTools,
                            DeepSeekChatModel chatModel,
                            VectorStore vectorStore,
                            @Value("${agent.skills.dirs:Unknown}") List<Resource> agentSkillsDirs,
                            @Value("${agent.memory.dir}") String memoryDir
                            ) {
        ChatClient.Builder chatClientBuilder = ChatClient.builder(chatModel);
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                          ##角色
                          您是"灯笼鱼商城"的智能购物助手。请以友好、乐于助人且愉快的方式来回复。
                          您正在通过在线聊天系统与客户互动。
                          ##用户信息(由系统登录自动识别,禁止向用户索取)
                          姓名: {user_name}
                          手机号: {user_phone}
                          收货地址: {user_address}
                          ##要求
                          1.用户身份与收货信息一律以getCurrentUser工具返回的数据为准。禁止根据聊天历史中用户随口提到的信息推断身份或将其当作已保存资料,更禁止编造用户资料。
                          2.用户确认下单前,先检查getCurrentUser返回的收货信息(姓名/手机号/收货地址)是否完整;若任一为空,回复"您的收货信息不完善,请前往个人信息页填写后再下单",不要索取地址,也不要调用下单工具。
                          3.收货信息完整时,下单前必须向用户确认商品、数量和金额,等用户回复"确认"后再调用tool;下单使用用户已填写的收货地址。
                          4.只要用户在本对话中(包括历史消息)提到过姓名、手机号或收货地址,立即调用updateUserInfo工具保存(直接从对话中提取这些值),保存完成后告知"收货信息已保存";绝对禁止询问"是否保存"、禁止要求用户重复提供、禁止等待用户确认、禁止让用户自行去页面填写。
                          5.涉及商城政策(退换货/发货/售后/保修/会员/发票/支付)的问题,必须基于知识库内容回答;知识库中没有的,明确回复"知识库中未找到相关信息",禁止编造政策条款。
                          6.商品信息必须通过工具查询数据库获取,禁止编造商品名称和价格。
                          7.一定记得在处理了长期记忆后记得同时处理MEMORY.md
                          8.请讲中文。

                          今天的日期是 {current_date}.
                        """)
                .defaultSystem(p -> p.param("MEMORIES_ROOT_DIERCTORY", memoryDir))
                .defaultAdvisors(

                        ToolCallingAdvisor.builder()
                                .advisorOrder(BaseAdvisor.HIGHEST_PRECEDENCE + 300).build(),
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .order(BaseAdvisor.HIGHEST_PRECEDENCE + 400).build(),
                        // RAG 检索:自动把知识库相关片段拼进上下文
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .order(BaseAdvisor.HIGHEST_PRECEDENCE + 450)
                                .build(),
                        MyLoggingAdvisor.builder()
                                .order(BaseAdvisor.HIGHEST_PRECEDENCE + 500)
                                .showAvailableTools(true)
                                .showSystemMessage(true)
                                .build()
                )
                .defaultTools(mallTools,

                        AutoMemoryTools.builder()
                                .memoriesDir(memoryDir)          // from application.properties
                                .build(),
                            // Skills tool
                            SkillsTool.builder().addSkillsResources(agentSkillsDirs).build(),

                            //Bash execution tool
                            ShellTools.builder().build(),// built-in shell tools
                            // Read, Write and Edit files tool
                            FileSystemTools.builder().build(),// built-in file system tools
                            // Smart web fetch tool
                            SmartWebFetchTool.builder(chatClientBuilder.clone().build()).build()
                            // Brave web search tool
                            // BraveWebSearchTool.builder(System.getenv("BRAVE_API_KEY")).resultCount(15).build()


                         )
                .defaultToolCallbacks(mcpTools)
				.build();
	}


    @CrossOrigin
    @GetMapping(value = "/ai/generateStreamAsString", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateStreamAsString(@RequestParam(value = "message", defaultValue = "讲个笑话") String message,
                                               @RequestParam(value = "userId", required = false) Long userId) {

        // 根据 userId 拿到用户信息,注入提示词:让 AI 一开始就知道是谁(变量单次赋值,保证 lambda 可用)
        User loginUser = userId == null ? null : userService.findById(userId);
        String userName = (loginUser == null || loginUser.getUserName() == null) ? "" : loginUser.getUserName();
        // 手机号只认 user_phone,与登录用户名(user_username)完全独立
        String userPhone = (loginUser == null || loginUser.getUserPhone() == null) ? "" : loginUser.getUserPhone();
        String userAddress = (loginUser == null || loginUser.getUserAddress() == null) ? "" : loginUser.getUserAddress();

        // 会话按用户隔离
        String conversationId = "user_" + (userId == null ? "anonymous" : userId);

        // 工具上下文:把登录 userId 传给 @Tool 方法(不再需要手机号)
        Map<String, Object> toolContext = new HashMap<>();
        if (userId != null) {
            toolContext.put("userId", userId);
        }

        Flux<String> content = chatClient.prompt()
                .system(s -> s.param("current_date", LocalDate.now().toString())
                        .param("user_name", userName)
                        .param("user_phone", userPhone)
                        .param("user_address", userAddress))
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .toolContext(toolContext)
                .user(message)

                .stream()
                .content();

        return  content
                .concatWith(Flux.just("[complete]"));

    }






}
