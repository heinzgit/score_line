import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import HomePage from './pages/HomePage'
import QueryPage from './pages/QueryPage'
import SchoolSearchPage from './pages/SchoolSearchPage'
import SchoolComparePage from './pages/SchoolComparePage'
import AIChatPage from './pages/AIChatPage'

function App() {
  return (
    <ConfigProvider locale={zhCN}>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/query" element={<QueryPage />} />
          <Route path="/school-search" element={<SchoolSearchPage />} />
          <Route path="/school-compare" element={<SchoolComparePage />} />
          <Route path="/ai-chat" element={<AIChatPage />} />
        </Routes>
      </BrowserRouter>
    </ConfigProvider>
  )
}

export default App
