<template>
  <div class="container">
    <div class="search-bar">
      <el-input
        v-model="searchForm.customerName"
        placeholder="请输入客户名称"
        class="search-input"
        @keyup.enter="loadData"
      >
        <template #append>
          <el-button @click="loadData">搜索</el-button>
        </template>
      </el-input>
      <el-button v-if="role === 'admin'" type="primary" @click="openAddModal">新增客户</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="customerId" label="客户ID" width="120" />
      <el-table-column prop="customerName" label="客户名称" />
      <el-table-column prop="contact" label="联系人" width="100" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column prop="email" label="邮箱" width="180" />
      <el-table-column prop="address" label="地址" />
      <el-table-column prop="level" label="客户等级" width="100">
        <template #default="scope">
          <el-tag :type="getLevelType(scope.row.level)">
            {{ scope.row.level }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button v-if="role === 'admin'" size="small" @click="openEditModal(scope.row)">编辑</el-button>
          <el-button v-if="role === 'admin'" size="small" type="danger" @click="deleteItem(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.pageNum"
      :page-sizes="[10, 20, 50, 100]"
      :page-size="pagination.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pagination.total"
    >
    </el-pagination>

    <el-dialog :title="isAdd ? '新增客户' : '编辑客户'" v-model="dialogVisible" width="500px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="formData.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="联系人" prop="contact">
          <el-input v-model="formData.contact" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="formData.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="客户等级">
          <el-select v-model="formData.level" placeholder="请选择客户等级">
            <el-option label="普通" value="普通" />
            <el-option label="VIP" value="VIP" />
            <el-option label="SVIP" value="SVIP" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import request from '../utils/request'

const role = ref(sessionStorage.getItem('role') || '')

const searchForm = reactive({
  customerName: ''
})

const tableData = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogVisible = ref(false)
const isAdd = ref(true)

const formData = reactive({
  customerId: '',
  customerName: '',
  contact: '',
  phone: '',
  email: '',
  address: '',
  level: '普通'
})

const formRules = {
  customerName: [
    { required: true, message: '请输入客户名称', trigger: 'blur' }
  ],
  contact: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const getLevelType = (level) => {
  switch (level) {
    case 'SVIP': return 'danger'
    case 'VIP': return 'warning'
    default: return 'info'
  }
}

const loadData = () => {
  request.get('/customer/list', {
    params: {
      customerName: searchForm.customerName,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
  }).then(res => {
    tableData.value = res.data.list
    pagination.total = res.data.total
  }).catch(err => {
    console.error('加载数据失败:', err)
  })
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  loadData()
}

const handleCurrentChange = (val) => {
  pagination.pageNum = val
  loadData()
}

const openAddModal = () => {
  isAdd.value = true
  formData.customerId = ''
  formData.customerName = ''
  formData.contact = ''
  formData.phone = ''
  formData.email = ''
  formData.address = ''
  formData.level = '普通'
  dialogVisible.value = true
}

const openEditModal = (row) => {
  isAdd.value = false
  formData.customerId = row.customerId
  formData.customerName = row.customerName
  formData.contact = row.contact
  formData.phone = row.phone
  formData.email = row.email || ''
  formData.address = row.address || ''
  formData.level = row.level || '普通'
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isAdd.value) {
        request.post('/customer', formData).then(res => {
          alert(res.msg)
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('新增失败:', err)
        })
      } else {
        request.put('/customer', formData).then(res => {
          alert(res.msg)
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('更新失败:', err)
        })
      }
    }
  })
}

const deleteItem = (row) => {
  if (confirm(`确定要删除客户「${row.customerName}」吗？`)) {
    request.delete(`/customer/${row.customerId}`).then(res => {
      alert(res.msg)
      loadData()
    }).catch(err => {
      console.error('删除失败:', err)
    })
  }
}

loadData()
</script>

<style scoped>
.container { padding: 20px; }
.search-bar { margin-bottom: 20px; display: flex; gap: 10px; }
.search-input { width: 300px; }
</style>