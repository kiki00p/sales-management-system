<template>
  <div class="container">
    <div class="search-bar">
      <el-input
        v-model="searchForm.productName"
        placeholder="请输入商品名称"
        class="search-input"
        @keyup.enter="loadData"
      >
        <template #append>
          <el-button @click="loadData">搜索</el-button>
        </template>
      </el-input>
      <el-button v-if="role === 'admin'" type="primary" @click="openAddModal">新增商品</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="productId" label="商品ID" width="120" />
      <el-table-column label="图片" width="80">
        <template #default="scope">
          <el-image
            v-if="scope.row.productImg"
            :src="'http://localhost:8081' + scope.row.productImg"
            :preview-src-list="['http://localhost:8081' + scope.row.productImg]"
            fit="cover"
            style="width: 50px; height: 50px; border-radius: 4px"
          />
          <span v-else style="color: #999; font-size: 12px">无图片</span>
        </template>
      </el-table-column>
      <el-table-column prop="productName" label="商品名称" />
      <el-table-column label="分类" width="120">
        <template #default="scope">
          {{ getCategoryName(scope.row.categoryId) }}
        </template>
      </el-table-column>
      <el-table-column prop="price" label="售价" width="100" />
      <el-table-column prop="costPrice" label="成本价" width="100" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
            {{ scope.row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="isAdd ? '新增商品' : '编辑商品'" v-model="dialogVisible" width="550px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="formData.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" filterable style="width: 100%">
            <el-option
              v-for="c in categoryList"
              :key="c.categoryId"
              :label="c.categoryName"
              :value="c.categoryId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="售价" prop="price">
          <el-input v-model.number="formData.price" type="number" step="0.01" placeholder="请输入售价" />
        </el-form-item>
        <el-form-item label="成本价" prop="costPrice">
          <el-input v-model.number="formData.costPrice" type="number" step="0.01" placeholder="请输入成本价" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input v-model.number="formData.stock" type="number" placeholder="请输入库存数量" />
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <img
              v-if="formData.productImg"
              :src="'http://localhost:8081' + formData.productImg"
              class="upload-preview"
            />
            <el-button v-else type="primary" plain>点击上传图片</el-button>
          </el-upload>
          <el-button
            v-if="formData.productImg"
            type="danger"
            size="small"
            plain
            style="margin-left: 10px"
            @click="formData.productImg = ''"
          >移除</el-button>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="formData.description" type="textarea" placeholder="请输入商品描述" rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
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

const role = ref(sessionStorage.getItem('role') || '')

const searchForm = reactive({
  productName: ''
})

const tableData = ref([])
const categoryList = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogVisible = ref(false)
const isAdd = ref(true)

const formData = reactive({
  productId: '',
  productName: '',
  categoryId: null,
  price: null,
  costPrice: null,
  stock: null,
  productImg: '',
  description: '',
  status: 1
})

const formRules = {
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入售价', trigger: 'blur' },
    { type: 'number', min: 0, message: '售价必须大于等于0', trigger: 'blur' }
  ],
  costPrice: [
    { required: true, message: '请输入成本价', trigger: 'blur' },
    { type: 'number', min: 0, message: '成本价必须大于等于0', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 0, message: '库存数量必须大于等于0', trigger: 'blur' }
  ]
}

const formRef = ref(null)

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(c => c.categoryId === categoryId)
  return category ? category.categoryName : categoryId
}

// 加载分类列表
const loadCategories = () => {
  request.get('/category/list', {
    params: { pageNum: 1, pageSize: 100 }
  }).then(res => {
    categoryList.value = res.data.list
  }).catch(err => {
    console.error('加载分类失败:', err)
  })
}

// 图片上传前校验
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isImage) {
    alert('只能上传图片文件!')
    return false
  }
  if (!isLt10M) {
    alert('图片大小不能超过10MB!')
    return false
  }
  return true
}

// 图片上传成功
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    formData.productImg = response.data
  } else {
    alert('上传失败: ' + response.msg)
  }
}

// 图片上传失败
const handleUploadError = () => {
  alert('图片上传失败，请检查后端服务是否启动')
}

const loadData = () => {
  request.get('/product/list', {
    params: {
      productName: searchForm.productName,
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
  formData.productId = ''
  formData.productName = ''
  formData.categoryId = null
  formData.price = null
  formData.costPrice = null
  formData.stock = null
  formData.productImg = ''
  formData.description = ''
  formData.status = 1
  if (categoryList.value.length === 0) loadCategories()
  dialogVisible.value = true
}

const openEditModal = (row) => {
  isAdd.value = false
  formData.productId = row.productId
  formData.productName = row.productName
  formData.categoryId = row.categoryId
  formData.price = row.price
  formData.costPrice = row.costPrice
  formData.stock = row.stock
  formData.productImg = row.productImg || ''
  formData.description = row.description || ''
  formData.status = row.status
  if (categoryList.value.length === 0) loadCategories()
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isAdd.value) {
        request.post('/product', formData).then(res => {
          alert(res.msg || '新增成功')
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('新增失败:', err)
          alert('新增失败: ' + (err.message || ''))
        })
      } else {
        request.put('/product', formData).then(res => {
          alert(res.msg || '更新成功')
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('更新失败:', err)
          alert('更新失败: ' + (err.message || ''))
        })
      }
    }
  })
}

const deleteItem = (row) => {
  if (confirm(`确定要删除商品「${row.productName}」吗？`)) {
    request.delete(`/product/${row.productId}`).then(res => {
      alert(res.msg || '删除成功')
      loadData()
    }).catch(err => {
      console.error('删除失败:', err)
    })
  }
}

loadData()
loadCategories()
</script>

<style scoped>
.container { padding: 20px; }
.search-bar { margin-bottom: 20px; display: flex; gap: 10px; }
.search-input { width: 300px; }
.upload-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}
</style>