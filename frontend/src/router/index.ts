import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'group-list',
      component: () => import('@/views/GroupListView.vue'),
    },
    {
      path: '/groups/:id',
      name: 'group-detail',
      component: () => import('@/views/GroupDetailView.vue'),
      props: (route) => ({ groupId: Number(route.params.id) }),
    },
  ],
})

export default router
