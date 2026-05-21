import { useState } from 'react'
import { Form, Input, Select, InputNumber, Table, Card, Typography, Button, message, Row, Col } from 'antd'
import { Link } from 'react-router-dom'
import { schoolService } from '../services/api'
import type { SchoolCompareDTO } from '../types'

const { Title } = Typography

const DISTRICTS = ['杨浦', '虹口', '静安', '普陀', '黄浦', '徐汇', '长宁', '闵行', '嘉定', '松江', '青浦', '金山', '浦东', '奉贤', '宝山', '崇明']
const BATCH_TYPES = ['平行志愿', '名额分配到区', '名额分配到校']

const SchoolComparePage = () => {
  const [form] = Form.useForm()
  const [compareData, setCompareData] = useState<SchoolCompareDTO | null>(null)
  const [compareLoading, setCompareLoading] = useState(false)

  const handleCompare = async (values: { schoolName1: string; batchType1?: string; schoolName2?: string; batchType2?: string; districtName?: string; year?: number }) => {
    if (!values.schoolName1) {
      message.warning('请输入要比较的学校名称')
      return
    }
    setCompareLoading(true)
    try {
      const data = await schoolService.compareSchools({
        schoolName1: values.schoolName1,
        batchType1: values.batchType1,
        schoolName2: values.schoolName2,
        batchType2: values.batchType2,
        districtName: values.districtName,
        year: values.year,
      })
      setCompareData(data)
    } catch (error) {
      message.error('比较失败')
    } finally {
      setCompareLoading(false)
    }
  }

  const compareColumns = [
    { title: '年份', dataIndex: 'year', key: 'year', width: 100 },
    { title: '学校1分数', dataIndex: 'score1', key: 'score1', width: 120, render: (v: number) => v ?? '-' },
    { title: '学校2分数', dataIndex: 'score2', key: 'score2', width: 120, render: (v: number) => v ?? '-' },
    { title: '分差', dataIndex: 'diff', key: 'diff', width: 100, render: (v: number) => {
      if (v === undefined || v === null) return '-'
      return v > 0 ? `+${v}` : String(v)
    }},
  ]

  return (
    <div style={{ padding: '24px' }}>
      <Title level={2}>学校分数线比较 <Link to="/">返回首页</Link></Title>
      <Card style={{ marginBottom: '24px' }}>
        <Form form={form} layout="inline" onFinish={handleCompare}>
          <Form.Item name="schoolName1" label="学校1" rules={[{ required: true }]}>
            <Input style={{ width: 140 }} placeholder="学校名称" />
          </Form.Item>
          <Form.Item name="batchType1" label="批次">
            <Select style={{ width: 130 }} allowClear placeholder="选择批次">
              {BATCH_TYPES.map(b => (
                <Select.Option key={b} value={b}>{b}</Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="schoolName2" label="学校2">
            <Input style={{ width: 140 }} placeholder="对比学校" />
          </Form.Item>
          <Form.Item name="batchType2" label="批次">
            <Select style={{ width: 130 }} allowClear placeholder="选择批次">
              {BATCH_TYPES.map(b => (
                <Select.Option key={b} value={b}>{b}</Select.Option>
              ))}
            </Select>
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
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={compareLoading}>比较</Button>
          </Form.Item>
        </Form>

        {compareData && (
          <div style={{ marginTop: '16px' }}>
            <Row gutter={16} style={{ marginBottom: '8px' }}>
              <Col span={12}>
                <strong>{compareData.schoolName1}</strong>
                {compareData.batchType1 && <span> ({compareData.batchType1})</span>}
              </Col>
              <Col span={12}>
                <strong>{compareData.schoolName2}</strong>
                {compareData.batchType2 && <span> ({compareData.batchType2})</span>}
              </Col>
            </Row>
            <Table
              dataSource={compareData.comparison}
              rowKey="year"
              columns={compareColumns}
              pagination={false}
              size="small"
            />
          </div>
        )}
      </Card>
    </div>
  )
}

export default SchoolComparePage