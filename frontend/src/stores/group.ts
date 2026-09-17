import { defineStore } from 'pinia'
import { groupApi } from '@/api/groupApi'
import type {
  Balance,
  CreateExpensePayload,
  CreateGroupPayload,
  Expense,
  Group,
  Settlement,
} from '@/types'

interface GroupState {
  groups: Group[]
  currentGroup: Group | null
  expenses: Expense[]
  balances: Balance[]
  settlements: Settlement[]
  loading: boolean
  error: string | null
}

export const useGroupStore = defineStore('group', {
  state: (): GroupState => ({
    groups: [],
    currentGroup: null,
    expenses: [],
    balances: [],
    settlements: [],
    loading: false,
    error: null,
  }),

  actions: {
    async fetchGroups() {
      this.loading = true
      this.error = null
      try {
        this.groups = await groupApi.list()
      } catch (e) {
        this.error = extractErrorMessage(e)
      } finally {
        this.loading = false
      }
    },

    async createGroup(payload: CreateGroupPayload) {
      const group = await groupApi.create(payload)
      this.groups.unshift(group)
      return group
    },

    async loadGroupDetail(groupId: number) {
      this.loading = true
      this.error = null
      try {
        const [group, expenses, balances, settlements] = await Promise.all([
          groupApi.get(groupId),
          groupApi.listExpenses(groupId),
          groupApi.getBalances(groupId),
          groupApi.getSettlements(groupId),
        ])
        this.currentGroup = group
        this.expenses = expenses
        this.balances = balances
        this.settlements = settlements
      } catch (e) {
        this.error = extractErrorMessage(e)
      } finally {
        this.loading = false
      }
    },

    async addMember(groupId: number, name: string) {
      const member = await groupApi.addMember(groupId, name)
      if (this.currentGroup) {
        this.currentGroup.members.push(member)
      }
    },

    async addExpense(groupId: number, payload: CreateExpensePayload) {
      await groupApi.addExpense(groupId, payload)
      await this.refreshFinancials(groupId)
    },

    async deleteExpense(groupId: number, expenseId: number) {
      await groupApi.deleteExpense(groupId, expenseId)
      await this.refreshFinancials(groupId)
    },

    async refreshFinancials(groupId: number) {
      const [expenses, balances, settlements] = await Promise.all([
        groupApi.listExpenses(groupId),
        groupApi.getBalances(groupId),
        groupApi.getSettlements(groupId),
      ])
      this.expenses = expenses
      this.balances = balances
      this.settlements = settlements
    },
  },
})

function extractErrorMessage(e: unknown): string {
  if (e && typeof e === 'object' && 'response' in e) {
    const response = (e as { response?: { data?: { messages?: string[] } } }).response
    const messages = response?.data?.messages
    if (messages && messages.length > 0) {
      return messages.join('; ')
    }
  }
  return '發生未預期的錯誤，請稍後再試'
}
