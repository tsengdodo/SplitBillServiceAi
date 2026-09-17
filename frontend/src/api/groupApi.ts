import { apiClient } from './client'
import type {
  Balance,
  CreateExpensePayload,
  CreateGroupPayload,
  Expense,
  Group,
  Member,
  Settlement,
} from '@/types'

export const groupApi = {
  list(): Promise<Group[]> {
    return apiClient.get('/groups').then((res) => res.data)
  },

  get(groupId: number): Promise<Group> {
    return apiClient.get(`/groups/${groupId}`).then((res) => res.data)
  },

  create(payload: CreateGroupPayload): Promise<Group> {
    return apiClient.post('/groups', payload).then((res) => res.data)
  },

  addMember(groupId: number, name: string): Promise<Member> {
    return apiClient.post(`/groups/${groupId}/members`, { name }).then((res) => res.data)
  },

  listExpenses(groupId: number): Promise<Expense[]> {
    return apiClient.get(`/groups/${groupId}/expenses`).then((res) => res.data)
  },

  addExpense(groupId: number, payload: CreateExpensePayload): Promise<Expense> {
    return apiClient.post(`/groups/${groupId}/expenses`, payload).then((res) => res.data)
  },

  deleteExpense(groupId: number, expenseId: number): Promise<void> {
    return apiClient.delete(`/groups/${groupId}/expenses/${expenseId}`).then(() => undefined)
  },

  getBalances(groupId: number): Promise<Balance[]> {
    return apiClient.get(`/groups/${groupId}/balances`).then((res) => res.data)
  },

  getSettlements(groupId: number): Promise<Settlement[]> {
    return apiClient.get(`/groups/${groupId}/settlements`).then((res) => res.data)
  },
}
