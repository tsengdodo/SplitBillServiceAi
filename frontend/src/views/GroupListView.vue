<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useGroupStore } from '@/stores/group'

const store = useGroupStore()
const router = useRouter()

const showForm = ref(false)
const groupName = ref('')
const memberNamesText = ref('')
const submitting = ref(false)
const formError = ref<string | null>(null)

onMounted(() => {
  store.fetchGroups()
})

function resetForm() {
  groupName.value = ''
  memberNamesText.value = ''
  formError.value = null
}

async function submitGroup() {
  const memberNames = memberNamesText.value
    .split(',')
    .map((n) => n.trim())
    .filter((n) => n.length > 0)

  if (!groupName.value.trim()) {
    formError.value = '請輸入群組名稱'
    return
  }
  if (memberNames.length === 0) {
    formError.value = '請至少輸入一位成員（用逗號分隔）'
    return
  }

  submitting.value = true
  formError.value = null
  try {
    const group = await store.createGroup({ name: groupName.value.trim(), memberNames })
    resetForm()
    showForm.value = false
    router.push({ name: 'group-detail', params: { id: group.id } })
  } catch {
    formError.value = '建立群組失敗，請稍後再試'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div>
    <div class="row" style="justify-content: space-between; margin-bottom: 16px">
      <h2 style="margin: 0">我的群組</h2>
      <button class="btn" @click="showForm = !showForm">
        {{ showForm ? '取消' : '+ 新增群組' }}
      </button>
    </div>

    <div v-if="showForm" class="card">
      <div style="margin-bottom: 12px">
        <label class="text-muted">群組名稱</label>
        <input v-model="groupName" class="input" placeholder="例如：日本旅遊" />
      </div>
      <div style="margin-bottom: 12px">
        <label class="text-muted">成員名單（用逗號分隔）</label>
        <input v-model="memberNamesText" class="input" placeholder="例如：小明, 小華, 小美" />
      </div>
      <p v-if="formError" class="negative">{{ formError }}</p>
      <button class="btn" :disabled="submitting" @click="submitGroup">
        {{ submitting ? '建立中...' : '建立群組' }}
      </button>
    </div>

    <p v-if="store.loading" class="text-muted">載入中...</p>
    <p v-if="store.error" class="negative">{{ store.error }}</p>

    <div v-if="!store.loading && store.groups.length === 0" class="text-muted">
      還沒有任何群組，點擊上方「新增群組」開始分帳吧！
    </div>

    <router-link
      v-for="group in store.groups"
      :key="group.id"
      :to="{ name: 'group-detail', params: { id: group.id } }"
      style="text-decoration: none; color: inherit"
    >
      <div class="card row" style="justify-content: space-between">
        <div>
          <strong>{{ group.name }}</strong>
          <div class="text-muted">{{ group.members.length }} 位成員</div>
        </div>
        <span class="text-muted">›</span>
      </div>
    </router-link>
  </div>
</template>
