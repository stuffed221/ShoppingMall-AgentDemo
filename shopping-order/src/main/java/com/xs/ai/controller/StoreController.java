package com.xs.ai.Controller;

import com.xs.ai.Entity.Store;
import com.xs.ai.Config.HttpResult;
import com.xs.ai.Service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/store")
@CrossOrigin
public class StoreController {

    @Autowired
    private StoreService storeService;

    @GetMapping("/list")
    public HttpResult list() {
        List<Store> stores = storeService.findAll();
        return HttpResult.successResult(stores);
    }

    @GetMapping("/search")
    public HttpResult search(@RequestParam(required = false) String name,
                             @RequestParam(required = false) String category) {
        if (name != null && !name.isEmpty()) {
            return HttpResult.successResult(storeService.findByName(name));
        }
        if (category != null && !category.isEmpty()) {
            return HttpResult.successResult(storeService.findByCategory(category));
        }
        return HttpResult.successResult(storeService.findAll());
    }

    @GetMapping("/detail")
    public HttpResult detail(@RequestParam Long id) {
        return HttpResult.successResult(storeService.findById(id));
    }

    @PostMapping("/add")
    public HttpResult add(@RequestBody Store store) {
        storeService.add(store);
        return HttpResult.successResult("添加成功");
    }

    @PutMapping("/update")
    public HttpResult update(@RequestBody Store store) {
        storeService.update(store);
        return HttpResult.successResult("修改成功");
    }

    @DeleteMapping("/delete")
    public HttpResult delete(@RequestParam Long id) {
        storeService.delete(id);
        return HttpResult.successResult("删除成功");
    }
}
