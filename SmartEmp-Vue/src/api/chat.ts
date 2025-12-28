import request from '@/utils/request'

/**
 * 求职者端聊天 API
 */
export const seekerChatApi = {
  // 获取会话列表
  getSessions(page = 1, size = 20) {
    return request.get('/chat/sessions', { params: { page, size } })
  },

  // 创建或获取会话
  createOrGetSession(targetUserId: number, jobId?: number) {
    return request.post('/chat/sessions', null, {
      params: { targetUserId, jobId }
    })
  },

  // 获取消息历史
  getMessages(sessionId: number, page = 1, size = 50) {
    return request.get(`/chat/sessions/${sessionId}/messages`, {
      params: { page, size }
    })
  },

  // 发送消息
  sendMessage(sessionId: number, content: string, messageType = 1) {
    return request.post(`/chat/sessions/${sessionId}/messages`, {
      content,
      msgType: messageType
    })
  },

  // 轮询获取新消息
  getNewMessages(sessionId: number, lastMessageId = 0) {
    return request.get(`/chat/sessions/${sessionId}/new`, {
      params: { lastMessageId }
    })
  },

  // 标记会话已读
  markAsRead(sessionId: number) {
    return request.post(`/chat/sessions/${sessionId}/read`)
  },

  // 获取未读消息数
  getUnreadCount() {
    return request.get('/chat/unread-count')
  }
}

/**
 * 企业端聊天 API
 */
export const companyChatApi = {
  // 获取会话列表
  getSessions(page = 1, size = 20) {
    return request.get('/company/chat/sessions', { params: { page, size } })
  },

  // 创建或获取会话
  createOrGetSession(targetUserId: number, jobId?: number) {
    return request.post('/company/chat/sessions', null, {
      params: { targetUserId, jobId }
    })
  },

  // 获取消息历史
  getMessages(sessionId: number, page = 1, size = 50) {
    return request.get(`/company/chat/sessions/${sessionId}/messages`, {
      params: { page, size }
    })
  },

  // 发送消息
  sendMessage(sessionId: number, content: string, messageType = 1) {
    return request.post(`/company/chat/sessions/${sessionId}/messages`, {
      content,
      msgType: messageType
    })
  },

  // 轮询获取新消息
  getNewMessages(sessionId: number, lastMessageId = 0) {
    return request.get(`/company/chat/sessions/${sessionId}/new`, {
      params: { lastMessageId }
    })
  },

  // 标记会话已读
  markAsRead(sessionId: number) {
    return request.post(`/company/chat/sessions/${sessionId}/read`)
  },

  // 获取未读消息数
  getUnreadCount() {
    return request.get('/company/chat/unread-count')
  }
}
