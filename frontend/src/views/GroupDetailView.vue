<script setup lang="ts">
import { onMounted, watch } from 'vue'
import { useGroupStore } from '@/stores/group'
import MemberManager from '@/components/MemberManager.vue'
import ExpenseForm from '@/components/ExpenseForm.vue'
import ExpenseList from '@/components/ExpenseList.vue'
import BalanceSummary from '@/components/BalanceSummary.vue'
import SettlementList from '@/components/SettlementList.vue'
import type { CreateExpensePayload } from '@/types'

const props = defineProps<{ groupId: number }>()
const store = useGroupStore()

function load() {
  store.loadGroupDetail(props.groupId)
}

onMounted(load)
watch(() => props.groupId, load)

async function handleAddMember(name: string) {
  await store.addMember(props.groupId, name)
}

async function handleAddExpense(payload: CreateExpensePayload) {
  await store.addExpense(props.groupId, payload)
}

async function handleDeleteExpense(expenseId: number) {
  await store.deleteExpense(props.groupId, expenseId)
}
</script>

<template>
  <div v-if="store.loading && !store.currentGroup" class="text-muted">載入中...</div>
  <p v-if="store.error" class="negative">{{ store.error }}</p>

  <div v-if="store.currentGroup">
    <router-link to="/" class="text-muted">‹ 回群組列表</router-link>
    <h2>{{ store.currentGroup.name }}</h2>

    <MemberManager :members="store.currentGroup.members" @add="handleAddMember" />

    <BalanceSummary :balances="store.balances" />
    <SettlementList :settlements="store.settlements" />

    <ExpenseForm :members="store.currentGroup.members" @submit="handleAddExpense" />
    <ExpenseList :expenses="store.expenses" @delete="handleDeleteExpense" />
  </div>
</template>
