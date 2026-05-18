import axios from 'axios'
import type { SchoolDTO, SchoolQueryRequest, SchoolQueryByRangeRequest, AdmissionScore, Result, SchoolCompareRequest, SchoolCompareDTO } from '../types'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

export const schoolService = {
  getScores: (name: string, districtName?: string, year?: number, batchType?: string) => {
    const params = new URLSearchParams();
    if (districtName) params.append('districtName', districtName);
    if (year) params.append('year', String(year));
    if (batchType) params.append('batchType', batchType);
    const queryString = params.toString();
    return api.get<Result<AdmissionScore[]>>(`/schools/${encodeURIComponent(name)}/scores${queryString ? '?' + queryString : ''}`).then(res => res.data.data);
  },

  queryByScore: (params: SchoolQueryRequest) =>
    api.post<Result<SchoolDTO[]>>('/schools/query', params).then(res => res.data.data),

  queryByScoreRange: (params: SchoolQueryByRangeRequest) =>
    api.post<Result<SchoolDTO[]>>('/schools/query/range', params).then(res => res.data.data),

  compareSchools: (params: SchoolCompareRequest) =>
    api.post<Result<SchoolCompareDTO>>('/schools/compare', params).then(res => res.data.data),
}
