import { useState } from 'react'
import { Form, Input, Select, InputNumber, Table, Card, Typography, Button, message } from 'antd'
import { Link } from 'react-router-dom'
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, LabelList } from 'recharts'
import { schoolService } from '../services/api'
import type { AdmissionScore } from '../types'

const { Title } = Typography

const DISTRICTS = ['杨浦', '虹口', '静安', '普陀', '黄浦', '徐汇', '长宁', '闵行', '嘉定', '松江', '青浦', '金山', '浦东', '奉贤', '宝山', '崇明']
const BATCH_TYPES = ['平行志愿', '名额分配到区', '名额分配到校']

const SchoolSearchPage = () => {
  const [form] = Form.useForm()
  const [scores, setScores] = useState<AdmissionScore[]>([])
  const [loading, setLoading] = useState(false)
  const [searchKeyword, setSearchKeyword] = useState('')
  const [searchParams, setSearchParams] = useState<{ districtName?: string; year?: number }>({})
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10 })

  const handleSearch = async (values: { schoolName: string; districtName?: string; year?: number; batchType?: string }) => {
    setLoading(true)
    setSearchKeyword(values.schoolName)
    setSearchParams({ districtName: values.districtName, year: values.year })
    setPagination({ current: 1, pageSize: 10 })
    try {
      const data = await schoolService.getScores(values.schoolName, values.districtName, values.year, values.batchType)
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

  // 检查是否显示趋势图：设了所在区但未设参考年份（查全部年份）
  const showTrendChart = searchParams.districtName && !searchParams.year

  // 按年份和批次聚合分数
  const getChartDataByBatch = (batchType: string) => {
    if (!showTrendChart || scores.length === 0) return []
    const filtered = scores.filter(s => s.batchType === batchType)
    const grouped: Record<number, { year: number; totalScore: number; count: number }> = {}
    for (const score of filtered) {
      const year = score.year
      if (!grouped[year]) {
        grouped[year] = { year, totalScore: 0, count: 0 }
      }
      grouped[year].totalScore += score.score
      grouped[year].count += 1
    }
    return Object.values(grouped)
      .map(item => ({ year: item.year, score: parseFloat((item.totalScore / item.count).toFixed(1)) }))
      .sort((a, b) => a.year - b.year)
  }

  const renderTrendChart = (batchType: string, color: string) => {
    const data = getChartDataByBatch(batchType)
    if (data.length === 0) return null

    const scores = data.map(d => d.score)
    const minScore = Math.min(...scores)
    const maxScore = Math.max(...scores)
    const range = maxScore - minScore

    const tickInterval = range > 30 ? 5 : 2
    const yMin = Math.floor(minScore / tickInterval) * tickInterval
    const yMax = Math.ceil(maxScore / tickInterval) * tickInterval

    return (
      <Card title={`${batchType} 录取分数趋势`} style={{ width: 400 }}>
        <ResponsiveContainer width="100%" height={250}>
          <LineChart data={data} margin={{ top: 20, right: 20, bottom: 20, left: 30 }}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="year" domain={['dataMin', 'dataMax']} padding={{ left: 20, right: 20 }} />
            <YAxis
              domain={[yMin, yMax]}
              tickCount={Math.floor((yMax - yMin) / tickInterval) + 1}
              tickFormatter={(val) => val}
            />
            <Tooltip />
            <Line type="monotone" dataKey="score" stroke={color} strokeWidth={2} dot={{ fill: color }}>
              <LabelList position="top" />
            </Line>
          </LineChart>
        </ResponsiveContainer>
      </Card>
    )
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
            <Input style={{ width: 200 }} placeholder="输入学校名称（支持*模糊匹配）" />
          </Form.Item>
          <Form.Item name="districtName" label="所在区">
            <Select style={{ width: 120 }} allowClear placeholder="选择区县">
              {DISTRICTS.map(d => (
                <Select.Option key={d} value={d}>{d}</Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="year" label="参考年份">
            <InputNumber min={2020} max={2025} style={{ width: 100 }} placeholder="不填查全部" />
          </Form.Item>
          <Form.Item name="batchType" label="批次">
            <Select style={{ width: 130 }} allowClear placeholder="选择批次">
              {BATCH_TYPES.map(b => (
                <Select.Option key={b} value={b}>{b}</Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>查询</Button>
          </Form.Item>
        </Form>
      </Card>

      {searchKeyword && (
        <>
          <Card title={`"${searchKeyword.replace('*', '')}" 查询结果 - 共 ${scores.length} 条记录`}>
            <Table
              dataSource={scores}
              rowKey="id"
              columns={columns}
              pagination={{
                ...pagination,
                showSizeChanger: true,
                pageSizeOptions: [10, 20, 50, 100],
                onShowSizeChange: (_, size) => setPagination(p => ({ ...p, pageSize: size })),
              }}
              locale={{ emptyText: '未找到该学校的记录' }}
            />
          </Card>

          {showTrendChart && (
            <div style={{ display: 'flex', gap: '16px', flexWrap: 'wrap' }}>
              {renderTrendChart('名额分配到区', '#1890ff')}
              {renderTrendChart('平行志愿', '#52c41a')}
            </div>
          )}
        </>
      )}
    </div>
  )
}

export default SchoolSearchPage
