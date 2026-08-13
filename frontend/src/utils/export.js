import * as XLSX from 'xlsx'
import { ElMessage } from 'element-plus'

export function exportToExcel(data, filename, sheetName = 'Sheet1') {
  if (!data || data.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }

  try {
    const ws = XLSX.utils.json_to_sheet(data)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, sheetName)
    
    const exportName = `${filename}_${new Date().toISOString().slice(0, 10)}.xlsx`
    XLSX.writeFile(wb, exportName)
    ElMessage.success(`导出成功：${exportName}`)
  } catch (error) {
    console.error('Export failed:', error)
    ElMessage.error('导出失败')
  }
}

export function exportClubs(clubs) {
  const data = clubs.map(c => ({
    '社团名称': c.name,
    '类别': c.category,
    '负责人': c.leader,
    '挂靠单位': c.department,
    '年度经费': c.annualBudget,
    '简介': c.description
  }))
  exportToExcel(data, '社团列表', '社团')
}

export function exportActivities(activities) {
  const data = activities.map(a => ({
    '活动名称': a.name,
    '所属社团': a.clubName,
    '开始时间': a.startTime ? new Date(a.startTime).toLocaleString() : '',
    '结束时间': a.endTime ? new Date(a.endTime).toLocaleString() : '',
    '状态': a.status,
    '参与人数': a.participantCount
  }))
  exportToExcel(data, '活动列表', '活动')
}

export function exportFinances(finances) {
  const data = finances.map(f => ({
    '类型': f.type === 'BUDGET' ? '预算' : '支出',
    '科目': f.category,
    '金额': f.amount,
    '说明': f.description,
    '状态': f.status
  }))
  exportToExcel(data, '经费报表', '经费')
}

export function exportUsers(users) {
  const data = users.map(u => ({
    '学号/工号': u.userId,
    '姓名': u.name,
    '学院': u.college,
    '角色': u.role,
    '状态': u.status
  }))
  exportToExcel(data, '用户列表', '用户')
}
