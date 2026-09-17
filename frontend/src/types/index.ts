export type SplitType = 'EQUAL' | 'CUSTOM'

export interface Member {
  id: number
  name: string
}

export interface Group {
  id: number
  name: string
  createdAt: string
  members: Member[]
}

export interface ShareInput {
  memberId: number
  amount: number
}

export interface Share {
  memberId: number
  memberName: string
  amount: number
}

export interface Expense {
  id: number
  description: string
  amount: number
  payerId: number
  payerName: string
  splitType: SplitType
  createdAt: string
  shares: Share[]
}

export interface Balance {
  memberId: number
  memberName: string
  netBalance: number
}

export interface Settlement {
  fromMemberId: number
  fromMemberName: string
  toMemberId: number
  toMemberName: string
  amount: number
}

export interface CreateGroupPayload {
  name: string
  memberNames: string[]
}

export interface CreateExpensePayload {
  description: string
  amount: number
  payerId: number
  splitType: SplitType
  participantIds?: number[]
  shares?: ShareInput[]
}

export interface ApiErrorBody {
  timestamp: string
  status: number
  error: string
  messages: string[]
}
