import { reactive } from 'vue'

// 侧边栏折叠状态
export const sidebarState = reactive({
    collapse: false
})

export function useSidebarStore() {
    return {
        state: sidebarState,
        get collapse() {
            return sidebarState.collapse
        },
        handleCollapse() {
            sidebarState.collapse = !sidebarState.collapse
        }
    }
}
