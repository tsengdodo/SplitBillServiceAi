<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import type { CreateExpensePayload, Member, SplitType } from '@/types'

const props = defineProps<{ members: Member[] }>()
const emit = defineEmits<{ submit: [payload: CreateExpensePayload] }>()

const description = ref('')
const amount = ref<number | null>(null)
const payerId = ref<number | null>(props.members[0]?.id ?? null)
const splitType = ref<SplitType>('EQUAL')
const participantIds = reactive<Set<number>>(new Set(props.members.map((m) => m.id)))
const customShares = reactive<Record<number, number | null>>({})
const error = ref<string | null>(null)
const submitting = ref(false)

watch(
  () => props.members,
  (members) => {
    if (payerId.value === null && members.length > 0) {
      payerId.value = members[0].id
    }
    for (const member of members) {
      if (!participantIds.has(member.id)) participantIds.add(member.id)
      if (!(member.id in customShares)) customShares[member.id] = null
    }
  },
  { immediate: true },
)

function toggleParticipant(memberId: number) {
  if (participantIds.has(memberId)) {
    participantIds.delete(memberId)
  } else {
    participantIds.add(memberId)
  }
}

const customTotal = computed(() =>
  Object.values(customShares).reduce((sum: number, v) => sum + (v ?? 0), 0),
)

async function submit() {
  error.value = null

  if (!description.value.trim()) {
    error.value = '請輸入支出說明'
    return
  }
  if (!amount.value || amount.value <= 0) {
    error.value = '請輸入有效金額'
    return
  }
  if (payerId.value === null) {
    error.value = '請選擇付款人'
    return
  }

  const payload: CreateExpensePayload = {
    description: description.value.trim(),
    amount: amount.value,
    payerId: payerId.value,
    splitType: splitType.value,
  }

  if (splitType.value === 'EQUAL') {
    const ids = Array.from(participantIds)
    if (ids.length === 0) {
      error.value = '請至少選擇一位分攤成員'
      return
    }
    payload.participantIds = ids
  } else {
    const shares = props.members
      .filter((m) => customShares[m.id] !== null && customShares[m.id]! > 0)
      .map((m) => ({ memberId: m.id, amount: customShares[m.id] as number }))
    if (shares.length === 0) {
      error.value = '請輸入至少一位成員的分攤金額'
      return
    }
    if (Math.abs(customTotal.value - amount.value) > 0.01) {
      error.value = `自訂分攤總和 (${customTotal.value}) 需等於支出總額 (${amount.value})`
      return
    }
    payload.shares = shares
  }

  submitting.value = true
  try {
    emit('submit', payload)
    description.value = ''
    amount.value = null
    for (const key of Object.keys(customShares)) {
      customShares[Number(key)] = null
    }
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="card">
    <h3 style="margin-top: 0">新增支出</h3>

    <div style="margin-bottom: 12px">
      <label class="text-muted">支出說明</label>
      <input v-model="description" class="input" placeholder="例如：晚餐" />
    </div>

    <div class="row" style="margin-bottom: 12px">
      <div style="flex: 1">
        <label class="text-muted">金額</label>
        <input v-model.number="amount" type="number" min="0" step="0.01" class="input" />
      </div>
      <div style="flex: 1">
        <label class="text-muted">付款人</label>
        <select v-model.number="payerId" class="input">
          <option v-for="m in props.members" :key="m.id" :value="m.id">{{ m.name }}</option>
        </select>
      </div>
    </div>

    <div style="margin-bottom: 12px">
      <label class="text-muted">分攤方式</label>
      <div class="row">
        <label><input type="radio" value="EQUAL" v-model="splitType" /> 平均分攤</label>
        <label><input type="radio" value="CUSTOM" v-model="splitType" /> 自訂金額</label>
      </div>
    </div>

    <div v-if="splitType === 'EQUAL'" style="margin-bottom: 12px">
      <label class="text-muted">分攤成員</label>
      <div class="row" style="flex-wrap: wrap">
        <label v-for="m in props.members" :key="m.id" style="margin-right: 8px">
          <input
            type="checkbox"
            :checked="participantIds.has(m.id)"
            @change="toggleParticipant(m.id)"
          />
          {{ m.name }}
        </label>
      </div>
    </div>

    <div v-else style="margin-bottom: 12px">
      <label class="text-muted">各成員分攤金額</label>
      <div v-for="m in props.members" :key="m.id" class="row" style="margin-bottom: 6px">
        <span style="width: 80px">{{ m.name }}</span>
        <input v-model.number="customShares[m.id]" type="number" min="0" step="0.01" class="input" />
      </div>
      <div class="text-muted">目前總和：{{ customTotal }}</div>
    </div>

    <p v-if="error" class="negative">{{ error }}</p>
    <button class="btn" :disabled="submitting" @click="submit">
      {{ submitting ? '新增中...' : '新增支出' }}
    </button>
  </div>
</template>
