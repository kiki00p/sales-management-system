<template>
  <div class="container">
    <div class="search-bar">
      <el-input
        v-model="searchForm.username"
        placeholder="请输入用户名"
        class="search-input"
        @keyup.enter="loadData"
      >
        <template #append>
          <el-button @click="loadData">搜索</el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="openAddModal">新增用户</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'success'">
            {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="openEditModal(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteItem(scope.row)">删除</el-button>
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

    <el-dialog :title="isAdd ? '新增用户' : '编辑用户'" v-model="dialogVisible" width="450px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" :prop="isAdd ? 'password' : ''">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" />
          <span v-if="!isAdd" style="color:#999;font-size:12px;">不填则保持原密码</span>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="formData.role" placeholder="请选择角色">
            <el-option label="管理员" value="admin" />
            <el-option label="普通用户" value="user" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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

const searchForm = reactive({
  username: ''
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
  userId: null,
  username: '',
  password: '',
  nickname: '',
  role: 'user',
  phone: '',
  status: 1
})

const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const loadData = () => {
  request.get('/sys-user/list', {
    params: {
      username: searchForm.username,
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
  formData.userId = null
  formData.username = ''
  formData.password = ''
  formData.nickname = ''
  formData.role = 'user'
  formData.phone = ''
  formData.status = 1
  dialogVisible.value = true
}

const openEditModal = (row) => {
  isAdd.value = false
  formData.userId = row.userId
  formData.username = row.username
  formData.password = ''
  formData.nickname = row.nickname
  formData.role = row.role
  formData.phone = row.phone || ''
  formData.status = row.status
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isAdd.value) {
        request.post('/sys-user', formData).then(res => {
          alert(res.msg)
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('新增失败:', err)
        })
      } else {
        const data = { ...formData }
        if (!data.password) {
          delete data.password
        }
        request.put('/sys-user', data).then(res => {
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
  if (confirm(`确定要删除用户「${row.username}」吗？`)) {
    request.delete(`/sys-user/${row.userId}`).then(res => {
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