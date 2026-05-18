import { useState } from 'react'
import { Form, Select, Input, InputNumber, Table, Card, Typography, Button } from 'antd'
import { Link } from 'react-router-dom'
import { schoolService } from '../services/api'
import type { SchoolDTO } from '../types'

const { Title } = Typography

const DISTRICTS = ['杨浦', '虹口', '静安', '普陀', '黄浦', '徐汇', '长宁', '闵行', '嘉定', '松江', '青浦', '金山', '浦东', '奉贤', '宝山', '崇明']
const BATCH_TYPES = ['平行志愿', '名额分配到区', '名额分配到校']

const QueryPage = () => {
  const [form] = Form.useForm()
  const [results, setResults] = useState<SchoolDTO[]>([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 20 })

  const handleQuery = async (values: { districtName: string; scoreMin: number; scoreMax: number; year?: number; batchType?: string; juniorHighName?: string }) => {
    setLoading(true)
    setPagination({ current: 1, pageSize: 20 })
    try {
      const data = await schoolService.queryByScoreRange({
        districtName: values.districtName,
        scoreMin: values.scoreMin,
        scoreMax: values.scoreMax,
        year: values.year,
        batchType: values.batchType,
        juniorHighName: values.juniorHighName,
      })
      setResults(data)
    } catch (error) {
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    { title: '批次', dataIndex: 'batchType', key: 'batchType' },
    { title: '学校名称', dataIndex: 'schoolName', key: 'schoolName' },
    { title: '区', dataIndex: 'districtName', key: 'districtName' },
    { title: '初中名称', dataIndex: 'juniorHighName', key: 'juniorHighName', render: (text: string) => text || '-' },
    { title: '年份', dataIndex: 'year', key: 'year' },
    { title: '录取分数', dataIndex: 'score', key: 'score' },
  ]

  return (
    <div style={{ padding: '24px' }}>
      <Title level={2}>中考志愿查询 <Link to="/">返回首页</Link></Title>
      <Card style={{ marginBottom: '24px' }}>
        <Form form={form} layout="inline" onFinish={handleQuery}>
          <Form.Item name="districtName" label="所在区" rules={[{ required: true }]}>
            <Select style={{ width: 150 }} placeholder="选择区县">
              {DISTRICTS.map(d => (
                <Select.Option key={d} value={d}>{d}</Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="scoreMin" label="最低分" rules={[{ required: true }]}>
            <InputNumber min={0} max={800} style={{ width: 100 }} placeholder="最低分" />
          </Form.Item>
          <Form.Item name="scoreMax" label="最高分" rules={[{ required: true }]}>
            <InputNumber min={0} max={800} style={{ width: 100 }} placeholder="最高分" />
          </Form.Item>
          <Form.Item name="year" label="参考年份">
            <InputNumber min={2020} max={2025} style={{ width: 120 }} placeholder="不填查3年" />
          </Form.Item>
          <Form.Item name="batchType" label="批次">
            <Select style={{ width: 130 }} allowClear placeholder="不填查全部">
              {BATCH_TYPES.map(b => (
                <Select.Option key={b} value={b}>{b}</Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="juniorHighName" label="初中名称">
            <Input style={{ width: 200 }} placeholder="名额分配到校时填写" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>查询</Button>
          </Form.Item>
        </Form>
      </Card>

      <Card>
        <Table
          dataSource={results}
          rowKey={(r, i) => `${r.batchType}-${r.schoolName}-${r.year}-${i}`}
          columns={columns}
          loading={loading}
          pagination={{
            ...pagination,
            showSizeChanger: true,
            pageSizeOptions: [20, 50, 100],
            onShowSizeChange: (_, size) => setPagination(p => ({ ...p, pageSize: size })),
          }}
        />
      </Card>
    </div>
  )
}

export default QueryPage
