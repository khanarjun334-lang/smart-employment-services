<template>
  <div class="chat-page">
    <!-- 左侧会话列表 -->
    <div class="session-list">
      <div class="session-header">
        <h3>消息</h3>
      </div>
      <div class="session-scroll">
        <div v-if="sessions.length === 0" class="empty-tip">
          <div class="empty-icon">💬</div>
          <p>暂无消息</p>
        </div>
        <div
          v-for="session in sessions"
          :key="session.id"
          class="session-item"
          :class="{ active: currentSessionId === session.id }"
          @click="selectSession(session)"
        >
          <div class="avatar">
            <img v-if="session.otherUserAvatar" :src="getAvatarUrl(session.otherUserAvatar)" alt="" />
            <template v-else>{{ session.otherUserName?.charAt(0) }}</template>
          </div>
          <div class="session-info">
            <div class="session-top">
              <span class="session-name">{{ session.otherUserName }}</span>
              <span class="session-time">{{ formatTime(session.lastMessageTime) }}</span>
            </div>
            <div class="session-bottom">
              <span class="session-msg">{{ session.lastMessage || '暂无消息' }}</span>
              <span v-if="session.unreadCount > 0" class="unread-badge">
                {{ session.unreadCount > 99 ? '99+' : session.unreadCount }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧聊天窗口 -->
    <div class="chat-window">
      <template v-if="currentSession">
        <!-- 聊天头部 -->
        <div class="chat-header">
          <div class="chat-title">
            <span class="name">{{ currentSession.otherUserName }}</span>
            <span v-if="currentSession.jobTitle" class="job-tag">{{ currentSession.jobTitle }}</span>
          </div>
          <!-- 显示正在沟通的职位 -->
          <div v-if="jobInfo" class="job-context">
            <span class="job-label">正在沟通职位：</span>
            <span class="job-name">{{ jobInfo.name }}</span>
            <span v-if="jobInfo.salary" class="job-salary">{{ jobInfo.salary }}</span>
            <button class="apply-btn" @click="handleApply">📤 投递简历</button>
          </div>
        </div>

        <!-- 消息列表 -->
        <div class="message-list" ref="messageListRef" @scroll="handleScroll">
          <div v-if="loading" class="loading-tip">加载中...</div>
          <div v-if="!hasMore && messages.length > 0" class="no-more-tip">— 没有更多消息了 —</div>
          
          <div
            v-for="msg in messages"
            :key="msg.id"
            class="message-item"
            :class="{ 'is-self': Number(msg.senderId) === currentUserId }"
          >
            <div class="msg-avatar" :class="{ 'self-avatar': Number(msg.senderId) === currentUserId }">
              <!-- 自己的消息显示自己的头像 -->
              <template v-if="Number(msg.senderId) === currentUserId">
                <img v-if="myAvatarUrl" :src="myAvatarUrl" alt="" />
                <template v-else>{{ currentUsername?.charAt(0) }}</template>
              </template>
              <!-- 对方的消息显示对方的头像 -->
              <template v-else>
                <img v-if="msg.senderAvatar" :src="getAvatarUrl(msg.senderAvatar)" alt="" />
                <template v-else>{{ msg.senderName?.charAt(0) }}</template>
              </template>
            </div>
            <div class="message-content">
              <div class="sender-name">{{ Number(msg.senderId) === currentUserId ? '我' : msg.senderName }}</div>
              <!-- 根据消息类型显示不同内容 -->
              <div v-if="msg.msgType === 2" class="message-bubble image-bubble">
                <img :src="getImageUrl(msg.content)" alt="图片" @click="previewImage(msg.content)" />
              </div>
              <div v-else class="message-bubble" v-html="renderEmoji(msg.content)"></div>
              <div class="message-time">{{ formatMessageTime(msg.createTime) }}</div>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
          <div class="toolbar">
            <button class="tool-btn" @click="toggleEmojiPicker" title="表情">😊</button>
            <button class="tool-btn" @click="triggerImageUpload" title="图片">🖼️</button>
            <input 
              type="file" 
              ref="imageInputRef" 
              accept="image/*" 
              style="display: none" 
              @change="handleImageSelect"
            />
          </div>
          
          <!-- 表情选择器 -->
          <div v-if="showEmojiPicker" class="emoji-picker">
            <div class="emoji-grid">
              <span 
                v-for="emoji in emojiList" 
                :key="emoji" 
                class="emoji-item"
                @click="insertEmoji(emoji)"
              >
                {{ emoji }}
              </span>
            </div>
          </div>
          
          <div class="input-row">
            <textarea
              v-model="inputMessage"
              placeholder="输入消息，按 Enter 发送..."
              @keydown.enter.exact.prevent="sendMessage"
              @focus="showEmojiPicker = false"
            ></textarea>
            <button 
              class="send-btn" 
              :disabled="!inputMessage.trim()" 
              @click="sendMessage"
            >
              发送
            </button>
          </div>
        </div>
        
        <!-- 图片预览 -->
        <div v-if="previewImageUrl" class="image-preview-modal" @click="previewImageUrl = ''">
          <img :src="previewImageUrl" alt="预览" />
        </div>
        
        <!-- 投递简历弹窗 -->
        <div v-if="applyVisible" class="apply-modal-overlay" @click.self="applyVisible = false">
          <div class="apply-modal">
            <div class="apply-modal-header">
              <h3>投递简历</h3>
              <button class="close-btn" @click="applyVisible = false">✕</button>
            </div>
            <div class="apply-modal-body">
              <div class="job-info-row">
                <span class="label">投递职位：</span>
                <span class="value">{{ jobInfo?.name }}</span>
              </div>
              <div class="form-group">
                <label>选择简历</label>
                <select v-model="applyForm.resumeId" class="form-select">
                  <option :value="0">请选择简历</option>
                  <option 
                    v-for="resume in resumeList" 
                    :key="resume.id" 
                    :value="resume.id"
                  >
                    {{ resume.resumeName }}{{ resume.isDefault === 1 ? ' (默认)' : '' }}
                  </option>
                </select>
              </div>
            </div>
            <div class="apply-modal-footer">
              <button class="btn-cancel" @click="applyVisible = false">取消</button>
              <button class="btn-submit" @click="submitApply">确认投递</button>
            </div>
          </div>
        </div>
      </template>

      <!-- 未选择会话 -->
      <div v-else class="no-session">
        <div class="no-session-icon">💬</div>
        <p>选择一个会话开始聊天</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, watch, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { seekerChatApi } from '@/api/chat'
import request from '@/utils/request'
import type { ChatSession, ChatMessage } from '@/types/chat'
import { getAvatarUrl } from '@/stores/user'

const route = useRoute()
const router = useRouter()

const currentUserId = ref<number>(0)
const currentUsername = ref<string>('')
const currentUserAvatar = ref<string>('')
const sessions = ref<ChatSession[]>([])
const currentSession = ref<ChatSession | null>(null)
const currentSessionId = ref<number | null>(null)
const messages = ref<ChatMessage[]>([])
const inputMessage = ref('')
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const messageListRef = ref<HTMLElement | null>(null)
const imageInputRef = ref<HTMLInputElement | null>(null)
let pollingTimer: number | null = null

// 从职位详情页跳转过来的职位信息
const jobInfo = ref<{ id: string; name: string; salary: string } | null>(null)

// 表情相关
const showEmojiPicker = ref(false)
const previewImageUrl = ref('')

// 投递相关
const applyVisible = ref(false)
const resumeList = ref<any[]>([])
const applyForm = reactive({
  jobId: 0,
  resumeId: 0
})

// 计算当前用户头像URL
const myAvatarUrl = computed(() => getAvatarUrl(currentUserAvatar.value))

const emojiList = [
  '😀', '😃', '😄', '😁', '😆', '😅', '🤣', '😂', '🙂', '😊',
  '😇', '🥰', '😍', '🤩', '😘', '😗', '😚', '😋', '😛', '😜',
  '🤪', '😝', '🤑', '🤗', '🤭', '🤫', '🤔', '🤐', '🤨', '😐',
  '😑', '😶', '😏', '😒', '🙄', '😬', '🤥', '😌', '😔', '😪',
  '🤤', '😴', '😷', '🤒', '🤕', '🤢', '🤮', '🤧', '🥵', '🥶',
  '🥴', '😵', '🤯', '🤠', '🥳', '😎', '🤓', '🧐', '😕', '😟',
  '🙁', '😮', '😯', '😲', '😳', '🥺', '😦', '😧', '😨', '😰',
  '😥', '😢', '😭', '😱', '😖', '😣', '😞', '😓', '😩', '😫',
  '👍', '👎', '👏', '🙌', '👐', '🤲', '🤝', '🙏', '✌️', '🤞',
  '🤟', '🤘', '👌', '🤏', '👈', '👉', '👆', '👇', '☝️', '✋',
  '❤️', '🧡', '💛', '💚', '💙', '💜', '🖤', '🤍', '🤎', '💔',
  '💯', '💢', '💥', '💫', '💦', '💨', '🔥', '✨', '🎉', '🎊'
]

onMounted(() => {
  const userId = localStorage.getItem('userId')
  if (userId) {
    currentUserId.value = Number(userId)
    console.log('当前用户ID:', currentUserId.value)
  }
  
  // 获取当前用户名
  const storedUsername = localStorage.getItem('username')
  if (storedUsername) {
    currentUsername.value = storedUsername
  }
  
  // 获取当前用户头像
  const storedAvatar = localStorage.getItem('avatar')
  if (storedAvatar) {
    currentUserAvatar.value = storedAvatar
  } else {
    // 从API获取
    request.get('/user/info').then(res => {
      if (res.code === 200 && res.data?.avatar) {
        currentUserAvatar.value = res.data.avatar
        localStorage.setItem('avatar', res.data.avatar)
      }
    }).catch(e => console.error('获取头像失败', e))
  }
  
  // 获取从职位详情页传来的职位信息
  if (route.query.jobId) {
    jobInfo.value = {
      id: route.query.jobId as string,
      name: route.query.jobName as string || '',
      salary: route.query.salary as string || ''
    }
  }
  
  loadSessions()
})

watch(() => route.params.sessionId, (newId) => {
  if (newId) {
    const id = Number(newId)
    const session = sessions.value.find(s => s.id === id)
    if (session) {
      selectSession(session)
    }
  }
}, { immediate: true })

onUnmounted(() => {
  stopPolling()
})

const loadSessions = async () => {
  try {
    const res = await seekerChatApi.getSessions()
    if (res.code === 200) {
      sessions.value = res.data.records || []
      const sessionId = route.params.sessionId
      if (sessionId) {
        const session = sessions.value.find(s => s.id === Number(sessionId))
        if (session) {
          selectSession(session)
        }
      }
    }
  } catch (e) {
    console.error('加载会话列表失败', e)
  }
}

const selectSession = async (session: ChatSession) => {
  currentSession.value = session
  currentSessionId.value = session.id
  messages.value = []
  page.value = 1
  hasMore.value = true
  router.replace(`/seeker/chat/${session.id}`)
  await loadMessages()
  if (session.unreadCount > 0) {
    await markAsRead(session.id)
    session.unreadCount = 0
  }
  startPolling()
  scrollToBottom()
}

const loadMessages = async () => {
  if (!currentSessionId.value || loading.value) return
  loading.value = true
  try {
    const res = await seekerChatApi.getMessages(currentSessionId.value, page.value)
    if (res.code === 200) {
      const newMessages = res.data.records || []
      messages.value = [...newMessages.reverse(), ...messages.value]
      hasMore.value = newMessages.length >= 50
    }
  } catch (e) {
    console.error('加载消息失败', e)
  } finally {
    loading.value = false
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || !currentSessionId.value) return
  const content = inputMessage.value.trim()
  inputMessage.value = ''
  try {
    const res = await seekerChatApi.sendMessage(currentSessionId.value, content)
    if (res.code === 200) {
      messages.value.push(res.data)
      scrollToBottom()
      if (currentSession.value) {
        currentSession.value.lastMessage = content
        currentSession.value.lastMessageTime = res.data.createTime
      }
    } else {
      ElMessage.error(res.msg || '发送失败')
      inputMessage.value = content
    }
  } catch (e) {
    ElMessage.error('发送失败')
    inputMessage.value = content
  }
}

const pollNewMessages = async () => {
  if (!currentSessionId.value) return
  const lastId = messages.value.length > 0 ? messages.value[messages.value.length - 1].id : 0
  try {
    const res = await seekerChatApi.getNewMessages(currentSessionId.value, lastId)
    if (res.code === 200 && res.data.length > 0) {
      messages.value.push(...res.data)
      scrollToBottom()
      await markAsRead(currentSessionId.value)
    }
  } catch (e) {
    console.error('轮询消息失败', e)
  }
}

const startPolling = () => {
  stopPolling()
  pollingTimer = window.setInterval(pollNewMessages, 3000)
}

const stopPolling = () => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
}

const markAsRead = async (sessionId: number) => {
  try {
    await seekerChatApi.markAsRead(sessionId)
  } catch (e) {
    console.error('标记已读失败', e)
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const handleScroll = () => {
  if (!messageListRef.value || loading.value || !hasMore.value) return
  if (messageListRef.value.scrollTop < 50) {
    page.value++
    loadMessages()
  }
}

const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
  if (diff < 172800000) return '昨天'
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const formatMessageTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

// 表情相关方法
const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value
}

const insertEmoji = (emoji: string) => {
  inputMessage.value += emoji
  showEmojiPicker.value = false
}

const renderEmoji = (content: string) => {
  // 简单返回内容，表情会自动显示
  return content
}

// 图片相关方法
const triggerImageUpload = () => {
  imageInputRef.value?.click()
}

const handleImageSelect = async (e: Event) => {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  
  // 检查文件大小（限制5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }
  
  // 上传图片
  try {
    const formData = new FormData()
    formData.append('file', file)
    
    const uploadRes = await fetch('http://localhost:8080/api/upload', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: formData
    })
    
    const result = await uploadRes.json()
    if (result.code === 200) {
      // 发送图片消息
      await sendImageMessage(result.data.url)
    } else {
      ElMessage.error(result.message || '上传失败')
    }
  } catch (error) {
    console.error('上传图片失败:', error)
    ElMessage.error('上传图片失败')
  }
  
  // 清空input
  target.value = ''
}

const sendImageMessage = async (imageUrl: string) => {
  if (!currentSessionId.value) return
  
  try {
    const res = await seekerChatApi.sendMessage(currentSessionId.value, imageUrl, 2) // 2表示图片类型
    if (res.code === 200) {
      messages.value.push(res.data)
      scrollToBottom()
      if (currentSession.value) {
        currentSession.value.lastMessage = '[图片]'
        currentSession.value.lastMessageTime = res.data.createTime
      }
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (e) {
    ElMessage.error('发送失败')
  }
}

const getImageUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const previewImage = (url: string) => {
  previewImageUrl.value = getImageUrl(url)
}

// 投递简历相关方法
const handleApply = async () => {
  if (!jobInfo.value || !jobInfo.value.id) {
    ElMessage.warning('请先从职位详情页进入聊天')
    return
  }
  
  applyForm.jobId = Number(jobInfo.value.id)
  
  try {
    const res = await request.get('/seeker/resumes', {
      params: { page: 1, size: 100 }
    })
    
    if (res.code === 200) {
      resumeList.value = res.data.records || []
      
      if (resumeList.value.length === 0) {
        if (confirm('您还没有简历，是否前往创建?')) {
          router.push('/seeker/resume')
        }
        return
      }
      
      const defaultResume = resumeList.value.find((r: any) => r.isDefault === 1)
      if (defaultResume) {
        applyForm.resumeId = defaultResume.id
      }
      
      applyVisible.value = true
    }
  } catch (error) {
    console.error('加载简历失败:', error)
    ElMessage.error('加载简历失败')
  }
}

const submitApply = async () => {
  if (!applyForm.resumeId) {
    ElMessage.warning('请选择简历')
    return
  }
  
  try {
    const res = await request.post('/seeker/applications', applyForm)
    if (res.code === 200) {
      ElMessage.success('投递成功')
      applyVisible.value = false
    } else {
      ElMessage.error(res.message || '投递失败')
    }
  } catch (error) {
    console.error('投递失败:', error)
    ElMessage.error('投递失败')
  }
}
</script>


<style scoped lang="scss">
.chat-page {
  display: flex;
  height: calc(100vh - 140px);
  background: #1a1a2e;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.session-list {
  width: 300px;
  background: #16162a;
  border-right: 1px solid rgba(103, 194, 58, 0.2);
  display: flex;
  flex-direction: column;
  
  .session-header {
    padding: 20px;
    border-bottom: 1px solid rgba(103, 194, 58, 0.2);
    
    h3 {
      margin: 0;
      font-size: 18px;
      color: #67c23a;
      font-weight: 600;
    }
  }
  
  .session-scroll {
    flex: 1;
    overflow-y: auto;
    
    &::-webkit-scrollbar {
      width: 6px;
    }
    &::-webkit-scrollbar-thumb {
      background: rgba(103, 194, 58, 0.3);
      border-radius: 3px;
    }
  }
  
  .empty-tip {
    padding: 60px 20px;
    text-align: center;
    color: #7f8c8d;
    
    .empty-icon {
      font-size: 48px;
      margin-bottom: 12px;
      opacity: 0.5;
    }
    
    p {
      margin: 0;
      font-size: 14px;
    }
  }
  
  .session-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px 20px;
    cursor: pointer;
    transition: all 0.2s;
    border-bottom: 1px solid rgba(255, 255, 255, 0.05);
    
    &:hover {
      background: rgba(103, 194, 58, 0.1);
    }
    
    &.active {
      background: rgba(103, 194, 58, 0.2);
      border-left: 3px solid #67c23a;
    }
    
    .avatar {
      width: 48px;
      height: 48px;
      border-radius: 50%;
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 18px;
      font-weight: 600;
      flex-shrink: 0;
      overflow: hidden;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }
    
    .session-info {
      flex: 1;
      min-width: 0;
      
      .session-top {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 6px;
        
        .session-name {
          font-size: 15px;
          font-weight: 500;
          color: #e0e0e0;
        }
        
        .session-time {
          font-size: 12px;
          color: #7f8c8d;
        }
      }
      
      .session-bottom {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .session-msg {
          flex: 1;
          font-size: 13px;
          color: #95a5a6;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        
        .unread-badge {
          background: #f56c6c;
          color: #fff;
          font-size: 11px;
          padding: 2px 6px;
          border-radius: 10px;
          min-width: 18px;
          text-align: center;
        }
      }
    }
  }
}

.chat-window {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #1a1a2e;
  
  .chat-header {
    padding: 16px 24px;
    border-bottom: 1px solid rgba(103, 194, 58, 0.2);
    background: #16162a;
    
    .chat-title {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .name {
        font-size: 16px;
        font-weight: 600;
        color: #e0e0e0;
      }
      
      .job-tag {
        font-size: 12px;
        color: #67c23a;
        padding: 4px 10px;
        background: rgba(103, 194, 58, 0.15);
        border-radius: 12px;
        border: 1px solid rgba(103, 194, 58, 0.3);
      }
    }
    
    .job-context {
      margin-top: 10px;
      padding: 10px 14px;
      background: rgba(103, 194, 58, 0.1);
      border-radius: 8px;
      border: 1px solid rgba(103, 194, 58, 0.2);
      display: flex;
      align-items: center;
      gap: 8px;
      
      .job-label {
        font-size: 13px;
        color: #95a5a6;
      }
      
      .job-name {
        font-size: 14px;
        font-weight: 500;
        color: #67c23a;
      }
      
      .job-salary {
        font-size: 14px;
        font-weight: 600;
        color: #f56c6c;
        margin-left: 8px;
      }
      
      .apply-btn {
        margin-left: auto;
        padding: 6px 16px;
        background: linear-gradient(135deg, #67c23a, #4a9c2d);
        border: none;
        border-radius: 6px;
        color: #fff;
        font-size: 13px;
        cursor: pointer;
        transition: all 0.2s;
        
        &:hover {
          transform: translateY(-1px);
          box-shadow: 0 2px 8px rgba(103, 194, 58, 0.4);
        }
      }
    }
  }
  
  .message-list {
    flex: 1;
    overflow-y: auto;
    padding: 20px 24px;
    
    &::-webkit-scrollbar {
      width: 6px;
    }
    &::-webkit-scrollbar-thumb {
      background: rgba(103, 194, 58, 0.3);
      border-radius: 3px;
    }
    
    .loading-tip, .no-more-tip {
      text-align: center;
      font-size: 12px;
      color: #7f8c8d;
      padding: 12px 0;
    }
    
    .message-item {
      display: flex;
      gap: 12px;
      margin-bottom: 24px;
      
      // 对方消息 - 左边
      .msg-avatar {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background: linear-gradient(135deg, #409eff, #2d7fd3);
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 16px;
        font-weight: 600;
        flex-shrink: 0;
        overflow: hidden;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
        
        &.self-avatar {
          background: linear-gradient(135deg, #67c23a, #4a9c2d);
        }
      }
      
      .message-content {
        display: flex;
        flex-direction: column;
        max-width: 65%;
        align-items: flex-start;
        
        .sender-name {
          font-size: 12px;
          color: #95a5a6;
          margin-bottom: 6px;
        }
        
        .message-bubble {
          padding: 12px 16px;
          background: #2c3e50;
          border-radius: 4px 16px 16px 16px;
          font-size: 14px;
          line-height: 1.6;
          word-break: break-word;
          color: #e0e0e0;
          
          &.image-bubble {
            padding: 4px;
            background: transparent;
            
            img {
              max-width: 200px;
              max-height: 200px;
              border-radius: 12px;
              cursor: pointer;
              transition: transform 0.2s;
              
              &:hover {
                transform: scale(1.02);
              }
            }
          }
        }
        
        .message-time {
          font-size: 11px;
          color: #7f8c8d;
          margin-top: 6px;
        }
      }
      
      // 自己消息 - 右边
      &.is-self {
        flex-direction: row-reverse;
        
        .message-content {
          align-items: flex-end;
          
          .sender-name {
            color: #67c23a;
          }
          
          .message-bubble {
            background: linear-gradient(135deg, #67c23a, #4a9c2d);
            color: #fff;
            border-radius: 16px 4px 16px 16px;
          }
          
          .message-time {
            text-align: right;
          }
        }
      }
    }
  }
  
  .input-area {
    padding: 16px 24px;
    border-top: 1px solid rgba(103, 194, 58, 0.2);
    background: #16162a;
    
    .toolbar {
      display: flex;
      gap: 8px;
      margin-bottom: 12px;
      
      .tool-btn {
        width: 36px;
        height: 36px;
        border: none;
        background: rgba(103, 194, 58, 0.1);
        border-radius: 8px;
        font-size: 18px;
        cursor: pointer;
        transition: all 0.2s;
        
        &:hover {
          background: rgba(103, 194, 58, 0.2);
          transform: scale(1.1);
        }
      }
    }
    
    .emoji-picker {
      background: #2c3e50;
      border-radius: 12px;
      padding: 12px;
      margin-bottom: 12px;
      border: 1px solid rgba(103, 194, 58, 0.2);
      
      .emoji-grid {
        display: grid;
        grid-template-columns: repeat(10, 1fr);
        gap: 4px;
        max-height: 200px;
        overflow-y: auto;
        
        &::-webkit-scrollbar {
          width: 6px;
        }
        &::-webkit-scrollbar-thumb {
          background: rgba(103, 194, 58, 0.3);
          border-radius: 3px;
        }
        
        .emoji-item {
          width: 32px;
          height: 32px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 20px;
          cursor: pointer;
          border-radius: 6px;
          transition: all 0.2s;
          
          &:hover {
            background: rgba(103, 194, 58, 0.2);
            transform: scale(1.2);
          }
        }
      }
    }
    
    .input-row {
      display: flex;
      gap: 12px;
      align-items: flex-end;
    }
    
    textarea {
      flex: 1;
      height: 60px;
      padding: 12px 16px;
      background: #1a1a2e;
      border: 1px solid rgba(103, 194, 58, 0.3);
      border-radius: 8px;
      color: #e0e0e0;
      font-size: 14px;
      resize: none;
      outline: none;
      transition: border-color 0.2s;
      
      &::placeholder {
        color: #7f8c8d;
      }
      
      &:focus {
        border-color: #67c23a;
      }
    }
    
    .send-btn {
      padding: 12px 24px;
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      border: none;
      border-radius: 8px;
      color: #fff;
      font-size: 14px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover:not(:disabled) {
        transform: translateY(-1px);
        box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
      }
      
      &:disabled {
        opacity: 0.5;
        cursor: not-allowed;
      }
    }
  }
  
  .image-preview-modal {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.9);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 9999;
    cursor: zoom-out;
    
    img {
      max-width: 90%;
      max-height: 90%;
      border-radius: 8px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
    }
  }
  
  .no-session {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #7f8c8d;
    
    .no-session-icon {
      font-size: 64px;
      margin-bottom: 16px;
      opacity: 0.5;
    }
    
    p {
      margin: 0;
      font-size: 16px;
    }
  }
}

// 投递弹窗样式
.apply-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9998;
}

.apply-modal {
  background: #1a1a2e;
  border-radius: 12px;
  width: 400px;
  max-width: 90%;
  border: 1px solid rgba(103, 194, 58, 0.3);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  
  .apply-modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    border-bottom: 1px solid rgba(103, 194, 58, 0.2);
    
    h3 {
      margin: 0;
      font-size: 16px;
      color: #67c23a;
    }
    
    .close-btn {
      background: none;
      border: none;
      font-size: 18px;
      color: #7f8c8d;
      cursor: pointer;
      
      &:hover {
        color: #e0e0e0;
      }
    }
  }
  
  .apply-modal-body {
    padding: 20px;
    
    .job-info-row {
      margin-bottom: 16px;
      padding: 12px;
      background: rgba(103, 194, 58, 0.1);
      border-radius: 8px;
      
      .label {
        color: #95a5a6;
        font-size: 13px;
      }
      
      .value {
        color: #67c23a;
        font-size: 14px;
        font-weight: 500;
      }
    }
    
    .form-group {
      label {
        display: block;
        margin-bottom: 8px;
        font-size: 14px;
        color: #e0e0e0;
      }
      
      .form-select {
        width: 100%;
        padding: 10px 12px;
        background: #16162a;
        border: 1px solid rgba(103, 194, 58, 0.3);
        border-radius: 6px;
        color: #e0e0e0;
        font-size: 14px;
        
        &:focus {
          outline: none;
          border-color: #67c23a;
        }
        
        option {
          background: #16162a;
          color: #e0e0e0;
        }
      }
    }
  }
  
  .apply-modal-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding: 16px 20px;
    border-top: 1px solid rgba(103, 194, 58, 0.2);
    
    .btn-cancel {
      padding: 8px 20px;
      background: transparent;
      border: 1px solid #7f8c8d;
      border-radius: 6px;
      color: #7f8c8d;
      font-size: 14px;
      cursor: pointer;
      
      &:hover {
        border-color: #e0e0e0;
        color: #e0e0e0;
      }
    }
    
    .btn-submit {
      padding: 8px 20px;
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      border: none;
      border-radius: 6px;
      color: #fff;
      font-size: 14px;
      cursor: pointer;
      
      &:hover {
        box-shadow: 0 2px 8px rgba(103, 194, 58, 0.4);
      }
    }
  }
}
</style>
