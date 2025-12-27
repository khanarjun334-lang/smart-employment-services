/**
 * 聊天会话
 */
export interface ChatSession {
  id: number
  sessionType: number
  otherUserId: number
  otherUserName: string
  otherUserAvatar: string
  jobId?: number
  jobTitle?: string
  lastMessage: string
  lastMessageTime: string
  unreadCount: number
  status: number
  createTime: string
}

/**
 * 聊天消息
 */
export interface ChatMessage {
  id: number
  sessionId: number
  senderId: number
  senderName: string
  senderAvatar: string
  receiverId: number
  content: string
  msgType: number  // 1-文字 2-图片 3-文件
  fileUrl?: string
  isRead: number   // 0-未读 1-已读
  readTime?: string
  createTime: string
}

/**
 * 发送消息请求
 */
export interface SendMessageRequest {
  content: string
  msgType?: number
  fileUrl?: string
}
