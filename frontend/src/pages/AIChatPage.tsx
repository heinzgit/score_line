import { useState, useRef, useEffect } from 'react'
import { Card, Typography, Input, Button, Spin } from 'antd'
import { SendOutlined, RobotOutlined, UserOutlined, HomeOutlined } from '@ant-design/icons'
import { Link } from 'react-router-dom'

const { Title } = Typography

interface Message {
  id: string
  role: 'user' | 'assistant'
  content: string
  timestamp: Date
}

const AIChatPage = () => {
  const [messages, setMessages] = useState<Message[]>([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [userInfo, setUserInfo] = useState<{
    districtName?: string
    score?: number
    juniorHighName?: string
  }>({})
  const messagesEndRef = useRef<HTMLDivElement>(null)

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }

  useEffect(() => {
    scrollToBottom()
  }, [messages])

  // Initial welcome message
  useEffect(() => {
    setMessages([{
      id: 'welcome',
      role: 'assistant',
      content: `欢迎使用上海中考志愿填报智能咨询！

我可以帮您：
- 根据您的中考分数，分析可录取的学校
- 解读三种录取批次的规则和策略
- 给出个性化的志愿填报建议

请告诉我您的：
1. 所在区（必填）
2. 中考分数（必填）
3. 初中学校名称（可选，用于名额分配到校分析）

您也可以直接描述您的问题，我来帮您分析！`,
      timestamp: new Date()
    }])
  }, [])

  const sendMessage = async () => {
    if (!input.trim() || loading) return

    const userMessage: Message = {
      id: Date.now().toString(),
      role: 'user',
      content: input,
      timestamp: new Date()
    }

    setMessages(prev => [...prev, userMessage])
    setInput('')
    setLoading(true)

    let assistantMessage: Message = {
      id: (Date.now() + 1).toString(),
      role: 'assistant',
      content: '正在思考...',
      timestamp: new Date()
    }

    try {
      const response = await fetch('/api/ai/chat', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          message: input,
          districtName: userInfo.districtName,
          score: userInfo.score,
          juniorHighName: userInfo.juniorHighName,
        }),
      })

      const data = await response.json()
      assistantMessage.content = data.data || '无响应'

      setMessages(prev => {
        const existing = prev.find(m => m.id === assistantMessage.id)
        if (existing) {
          return prev.map(m => m.id === assistantMessage.id ? assistantMessage : m)
        }
        return [...prev, assistantMessage]
      })
    } catch (error) {
      console.error('Error:', error)
      assistantMessage.content = '连接失败，请重试'
      setMessages(prev => {
        const existing = prev.find(m => m.id === assistantMessage.id)
        if (existing) {
          return prev.map(m => m.id === assistantMessage.id ? assistantMessage : m)
        }
        return [...prev, assistantMessage]
      })
    } finally {
      setLoading(false)
    }
  }

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      sendMessage()
    }
  }

  // Quick action buttons for common queries
  const quickActions = [
    { label: '我是杨浦区考生，720分', action: () => {
      setUserInfo({ districtName: '杨浦', score: 720 })
      setInput('我是杨浦区的考生，中考分数是720分，请帮我分析可以报考哪些学校')
    }},
    { label: '我是浦东考生，680分', action: () => {
      setUserInfo({ districtName: '浦东', score: 680 })
      setInput('我是浦东新区的考生，中考分数是680分，请帮我分析可以报考哪些学校')
    }},
    { label: '解释三种录取批次', action: () => {
      setInput('请详细解释上海中考的三种录取批次规则')
    }},
    { label: '名额分配到校是什么', action: () => {
      setInput('名额分配到校是什么意思？需要满足什么条件？')
    }}
  ]

  return (
    <div style={{ padding: '24px', maxWidth: '900px', margin: '0 auto' }}>
      <Title level={2}>
        <RobotOutlined /> AI智能志愿咨询
        <Link to="/" style={{ fontSize: '14px', marginLeft: '16px' }}>
          <HomeOutlined /> 返回首页
        </Link>
      </Title>

      {/* User Info Card */}
      <Card size="small" style={{ marginBottom: '16px' }}>
        <div style={{ display: 'flex', gap: '16px', alignItems: 'center' }}>
          <span>当前信息：</span>
          <span>区：{userInfo.districtName || '未设置'}</span>
          <span>分数：{userInfo.score || '未设置'}</span>
          <span>初中：{userInfo.juniorHighName || '未设置'}</span>
        </div>
      </Card>

      {/* Quick Actions */}
      <div style={{ marginBottom: '16px', display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
        {quickActions.map(action => (
          <Button key={action.label} size="small" onClick={action.action}>
            {action.label}
          </Button>
        ))}
      </div>

      {/* Chat Messages */}
      <Card
        style={{
          height: 'calc(100vh - 350px)',
          minHeight: '400px',
          marginBottom: '16px',
          overflow: 'auto'
        }}
        bodyStyle={{ height: '100%', display: 'flex', flexDirection: 'column' }}
      >
        <div style={{ flex: 1, overflow: 'auto' }}>
          {messages.map(msg => (
            <div
              key={msg.id}
              style={{
                display: 'flex',
                justifyContent: msg.role === 'user' ? 'flex-end' : 'flex-start',
                marginBottom: '16px'
              }}
            >
              <div style={{
                maxWidth: '70%',
                padding: '12px 16px',
                borderRadius: '12px',
                backgroundColor: msg.role === 'user' ? '#1890ff' : '#f0f0f0',
                color: msg.role === 'user' ? '#fff' : '#333',
                whiteSpace: 'pre-wrap',
                wordBreak: 'break-word'
              }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '4px' }}>
                  {msg.role === 'user' ? <UserOutlined /> : <RobotOutlined />}
                  <span style={{ fontSize: '12px', opacity: 0.7 }}>
                    {msg.timestamp.toLocaleTimeString()}
                  </span>
                </div>
                {msg.content}
              </div>
            </div>
          ))}
          {loading && (
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', padding: '12px' }}>
              <Spin size="small" />
              <span>AI正在分析...</span>
            </div>
          )}
          <div ref={messagesEndRef} />
        </div>
      </Card>

      {/* Input Area */}
      <Card>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Input.TextArea
            value={input}
            onChange={e => setInput(e.target.value)}
            onKeyPress={handleKeyPress}
            placeholder="输入您的问题..."
            autoSize={{ minRows: 2, maxRows: 4 }}
            style={{ flex: 1 }}
          />
          <Button
            type="primary"
            icon={<SendOutlined />}
            onClick={sendMessage}
            loading={loading}
            style={{ height: 'auto' }}
          >
            发送
          </Button>
        </div>
      </Card>
    </div>
  )
}

export default AIChatPage