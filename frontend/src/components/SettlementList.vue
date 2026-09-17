<script setup lang="ts">
import type { Settlement } from '@/types'

const props = defineProps<{ settlements: Settlement[] }>()
</script>

<template>
  <div class="card">
    <h3 style="margin-top: 0">結算建議</h3>
    <div v-if="props.settlements.length === 0" class="text-muted">目前帳目已經打平，不需要轉帳 🎉</div>
    <div
      v-for="(s, idx) in props.settlements"
      :key="idx"
      class="row"
      style="justify-content: space-between; padding: 6px 0"
    >
      <span>{{ s.fromMemberName }} → {{ s.toMemberName }}</span>
      <strong>${{ s.amount.toFixed(2) }}</strong>
    </div>
  </div>
</template>
