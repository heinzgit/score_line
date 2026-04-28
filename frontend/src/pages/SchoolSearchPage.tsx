import { useState } from 'react'
import { Form, Input, Table, Card, Typography, Button, message } from 'antd'
import { Link } from 'react-router-dom'
import { schoolService } from '../services/api'
import type { AdmissionScore } from '../types'

const { Title } = Typography

const SchoolSearchPage = () => {
  const [form] = Form.useForm()
  const [scores, setScores] = useState<AdmissionScore[]>([])
  const [loading, setLoading] = useState(false)
  const [searchKeyword, setSearchKeyword] = useState('')

  const handleSearch = async (values: { schoolName: string }) => {
    setLoading(true)
    setSearchKeyword(values.schoolName)
    try {
      const data = await schoolService.getScores(values.schoolName)
      setScores(data)
      if (data.length === 0) {
        message.info('未找到该学校的记录')
      }
    } catch (error) {
      message.error('查询失败')
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    { title: '学校名称', dataIndex: 'schoolName', key: 'schoolName' },
    { title: '区', dataIndex: 'districtName', key: 'districtName' },
    { title: '批次', dataIndex: 'batchType', key: 'batchType' },
    { title: '初中名称', dataIndex: 'juniorHighName', key: 'juniorHighName', render: (text: string) => text || '-' },
    { title: '年份', dataIndex: 'year', key: 'year' },
    { title: '录取分数', dataIndex: 'score', key: 'score' },
  ]

  return (
    <div style={{ padding: '24px' }}>
      <Title level={2}>学校分数线查询 <Link to="/">返回首页</Link></Title>
      <Card style={{ marginBottom: '24px' }}>
        <Form form={form} layout="inline" onFinish={handleSearch}>
          <Form.Item name="schoolName" label="学校名称" rules={[{ required: true }]}>
            <Input style={{ width: 300 }} placeholder="输入学校名称（支持*模糊匹配）" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>查询</Button>
          </Form.Item>
        </Form>
      </Card>

      {searchKeyword && (
        <Card title={`"${searchKeyword.replace('*', '')}" 查询结果 - 共 ${scores.length} 条记录`}>
          <Table
            dataSource={scores}
            rowKey="id"
            columns={columns}
            pagination={{ pageSize: 10 }}
            locale={{ emptyText: '未找到该学校的记录' }}
          />
        </Card>
      )}
    </div>
  )
}

export default SchoolSearchPage
