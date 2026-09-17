<script setup lang="ts">
import { ref } from 'vue'
import type { Member } from '@/types'

const props = defineProps<{ members: Member[] }>()
const emit = defineEmits<{ add: [name: string] }>()

const newName = ref('')
const submitting = ref(false)

async function submit() {
  const name = newName.value.trim()
  if (!name) return
  submitting.value = true
  try {
    emit('add', name)
    newName.value = ''
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="card">
    <h3 style="margin-top: 0">成員</h3>
    <div class="row" style="flex-wrap: wrap; margin-bottom: 12px">
      <span
        v-for="member in props.members"
        :key="member.id"
        style="background: #eef6f2; padding: 4px 10px; border-radius: 999px; font-size: 13px"
      >
        {{ member.name }}
      </span>
    </div>
    <div class="row">
      <input
        v-model="newName"
        class="input"
        placeholder="新增成員名稱"
        @keyup.enter="submit"
      />
      <button class="btn secondary" :disabled="submitting" @click="submit">新增</button>
    </div>
  </div>
</template>
