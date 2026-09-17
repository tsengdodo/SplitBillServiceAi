<script setup lang="ts">
import type { Expense } from '@/types'

const props = defineProps<{ expenses: Expense[] }>()
const emit = defineEmits<{ delete: [expenseId: number] }>()

function formatDate(iso: string) {
  return new Date(iso).toLocaleString('zh-TW', { dateStyle: 'short', timeStyle: 'short' })
}
</script>

<template>
  <div class="card">
    <h3 style="margin-top: 0">支出紀錄</h3>
    <div v-if="props.expenses.length === 0" class="text-muted">尚無支出紀錄</div>
    <div
      v-for="expense in props.expenses"
      :key="expense.id"
      style="border-bottom: 1px solid var(--color-border); padding: 10px 0"
    >
      <div class="row" style="justify-content: space-between">
        <div>
          <strong>{{ expense.description }}</strong>
          <div class="text-muted">
            {{ expense.payerName }} 支付了 ${{ expense.amount }} · {{ formatDate(expense.createdAt) }}
          </div>
        </div>
        <div class="row">
          <strong>${{ expense.amount }}</strong>
          <button class="btn danger" style="padding: 4px 10px" @click="emit('delete', expense.id)">刪除</button>
        </div>
      </div>
      <div class="text-muted" style="margin-top: 4px">
        分攤：
        <span v-for="(share, idx) in expense.shares" :key="share.memberId">
          {{ share.memberName }} ${{ share.amount }}<span v-if="idx < expense.shares.length - 1">、</span>
        </span>
      </div>
    </div>
  </div>
</template>
