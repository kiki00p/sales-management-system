<template>
  <div class="container">
    <div class="search-bar">
      <el-input
        v-model="searchForm.categoryName"
        placeholder="请输入分类名称"
        class="search-input"
        @keyup.enter="loadData"
      >
        <template #append>
          <el-button @click="loadData">搜索</el-button>
        </template>
      </el-input>
      <el-button v-if="role === 'admin'" type="primary" @click="openAddModal">新增分类</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="categoryId" label="分类ID" width="100" />
      <el-table-column prop="categoryName" label="分类名称" />
      <el-table-column prop="parentId" label="上级分类ID" width="120">
        <template #default="scope">
          {{ scope.row.parentId || '无' }}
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

    <el-dialog :title="isAdd ? '新增分类' : '编辑分类'" v-model="dialogVisible" width="400px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="formData.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类ID">
          <el-input v-model.number="formData.parentId" type="number" placeholder="请输入上级分类ID（可选）" />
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
  categoryName: ''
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
  categoryId: null,
  categoryName: '',
  parentId: null
})

const formRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const loadData = () => {
  request.get('/category/list', {
    params: {
      categoryName: searchForm.categoryName,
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
  formData.categoryId = null
  formData.categoryName = ''
  formData.parentId = null
  dialogVisible.value = true
}

const openEditModal = (row) => {
  isAdd.value = false
  formData.categoryId = row.categoryId
  formData.categoryName = row.categoryName
  formData.parentId = row.parentId
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isAdd.value) {
        request.post('/category', formData).then(res => {
          alert(res.msg)
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('新增失败:', err)
        })
      } else {
        request.put('/category', formData).then(res => {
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
  if (confirm(`确定要删除分类「${row.categoryName}」吗？`)) {
    request.delete(`/category/${row.categoryId}`).then(res => {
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