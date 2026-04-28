import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import HomePage from './pages/HomePage'
import QueryPage from './pages/QueryPage'
import SchoolSearchPage from './pages/SchoolSearchPage'

function App() {
  return (
    <ConfigProvider locale={zhCN}>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/query" element={<QueryPage />} />
          <Route path="/school-search" element={<SchoolSearchPage />} />
        </Routes>
      </BrowserRouter>
    </ConfigProvider>
  )
}

export default App
