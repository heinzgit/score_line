import axios from 'axios'
import type { SchoolDTO, SchoolQueryRequest, SchoolQueryByRangeRequest, AdmissionScore, Result } from '../types'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

export const schoolService = {
  getScores: (name: string) =>
    api.get<Result<AdmissionScore[]>>(`/schools/${encodeURIComponent(name)}/scores`).then(res => res.data.data),

  queryByScore: (params: SchoolQueryRequest) =>
    api.post<Result<SchoolDTO[]>>('/schools/query', params).then(res => res.data.data),

  queryByScoreRange: (params: SchoolQueryByRangeRequest) =>
    api.post<Result<SchoolDTO[]>>('/schools/query/range', params).then(res => res.data.data),
}
