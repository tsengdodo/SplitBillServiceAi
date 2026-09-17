<script setup lang="ts">
import type { Balance } from '@/types'

const props = defineProps<{ balances: Balance[] }>()
</script>

<template>
  <div class="card">
    <h3 style="margin-top: 0">餘額總覽</h3>
    <div
      v-for="balance in props.balances"
      :key="balance.memberId"
      class="row"
      style="justify-content: space-between; padding: 6px 0"
    >
      <span>{{ balance.memberName }}</span>
      <span :class="balance.netBalance >= 0 ? 'positive' : 'negative'">
        {{ balance.netBalance >= 0 ? '應收' : '應付' }} ${{ Math.abs(balance.netBalance).toFixed(2) }}
      </span>
    </div>
  </div>
</template>
