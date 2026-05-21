import { Card, Button } from 'antd'
import { useNavigate } from 'react-router-dom'
import { ArrowRightOutlined, RobotOutlined } from '@ant-design/icons'

const HomePage = () => {
  const navigate = useNavigate()

  return (
    <div style={{ padding: '50px', textAlign: 'center' }}>
      <h1 style={{ fontSize: '36px', marginBottom: '50px' }}>上海中考志愿填报辅助系统</h1>
      <Card style={{ maxWidth: '600px', margin: '0 auto' }}>
        <h2>欢迎使用</h2>
        <p style={{ margin: '20px 0', color: '#666' }}>
          根据您的中考分数，查询可录取的学校
        </p>
        <div style={{ display: 'flex', gap: '16px', justifyContent: 'center', flexWrap: 'wrap' }}>
          <Button type="primary" size="large" onClick={() => navigate('/query')}>
            按分数查学校 <ArrowRightOutlined />
          </Button>
          <Button size="large" onClick={() => navigate('/school-search')}>
            查学校分数线 <ArrowRightOutlined />
          </Button>
          <Button size="large" onClick={() => navigate('/school-compare')}>
            学校分数线比较 <ArrowRightOutlined />
          </Button>
          <Button size="large" icon={<RobotOutlined />} onClick={() => navigate('/ai-chat')}>
            AI智能咨询 <ArrowRightOutlined />
          </Button>
        </div>
      </Card>
    </div>
  )
}

export default HomePage
