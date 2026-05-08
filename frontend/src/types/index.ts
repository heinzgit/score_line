export interface AdmissionScore {
  id: number;
  schoolName: string;
  districtName: string;
  batchType: string;
  juniorHighName?: string;
  year: number;
  score: number;
}

export interface SchoolQueryRequest {
  districtName: string;
  score: number;
  year?: number;
  batchType?: string;
  juniorHighName?: string;
}

export interface SchoolQueryByRangeRequest {
  districtName: string;
  scoreMin: number;
  scoreMax: number;
  year?: number;
  batchType?: string;
  juniorHighName?: string;
}

export interface SchoolDTO {
  schoolName: string;
  districtName: string;
  batchType: string;
  juniorHighName?: string;
  year: number;
  score: number;
}

export interface Result<T> {
  code: number;
  message: string;
  data: T;
}

export interface ChatMessage {
  role: 'user' | 'assistant';
  content: string;
}

export interface ChatRequest {
  message: string;
  history?: ChatMessage[];
  districtName?: string;
  score?: number;
  juniorHighName?: string;
  year?: number;
}

export const BATCH_TYPES = ['名额分配到区', '名额分配到校', '平行志愿'] as const;
