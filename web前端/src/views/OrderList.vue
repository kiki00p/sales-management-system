<template>
  <div class="container">
    <div class="search-bar">
      <el-input
        v-model="searchForm.customerId"
        placeholder="请输入客户ID"
        class="search-input"
        @keyup.enter="loadData"
      >
        <template #append>
          <el-button @click="loadData">搜索</el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="openAddModal">新增订单</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="orderId" label="订单ID" width="120" />
      <el-table-column prop="customerId" label="客户ID" width="120" />
      <el-table-column prop="userId" label="操作员ID" width="100" />
      <el-table-column prop="orderTime" label="下单时间" width="180" />
      <el-table-column prop="totalAmount" label="订单金额" width="120" />
      <el-table-column prop="payStatus" label="支付状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.payStatus === 1 ? 'success' : 'warning'">
            {{ scope.row.payStatus === 1 ? '已支付' : '未支付' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="orderStatus" label="订单状态" width="100">
        <template #default="scope">
          <el-tag :type="getOrderStatusType(scope.row.orderStatus)">
            {{ getOrderStatusText(scope.row.orderStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="230">
        <template #default="scope">
          <el-button size="small" type="info" @click="viewDetail(scope.row)">详情</el-button>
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

    <!-- 新增/编辑订单弹窗 -->
    <el-dialog :title="isAdd ? '新增订单' : '编辑订单'" v-model="dialogVisible" width="700px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="客户" prop="customerId">
          <el-select v-model="formData.customerId" placeholder="请选择客户" filterable style="width: 100%">
            <el-option
              v-for="c in customerList"
              :key="c.customerId"
              :label="c.customerName + ' (' + c.customerId + ')'"
              :value="c.customerId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="操作员ID" prop="userId">
          <el-input v-model.number="formData.userId" type="number" placeholder="请输入操作员ID" />
        </el-form-item>
        <el-form-item label="支付状态">
          <el-radio-group v-model="formData.payStatus">
            <el-radio :label="1">已支付</el-radio>
            <el-radio :label="0">未支付</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="formData.orderStatus" placeholder="请选择订单状态">
            <el-option label="待确认" :value="0" />
            <el-option label="已确认" :value="1" />
            <el-option label="已发货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>

        <!-- 商品选择区域（仅新增时显示） -->
        <el-form-item label="商品列表" v-if="isAdd">
          <div class="items-section">
            <div class="item-row" v-for="(item, index) in formData.items" :key="index">
              <el-select
                v-model="item.productId"
                placeholder="选择商品"
                filterable
                style="width: 250px"
                @change="onProductChange(index)"
              >
                <el-option
                  v-for="p in productList"
                  :key="p.productId"
                  :label="p.productName + ' (¥' + p.price + ')'"
                  :value="p.productId"
                />
              </el-select>
              <el-input-number
                v-model="item.quantity"
                :min="1"
                :max="999"
                @change="calcSubTotal(index)"
                style="width: 120px; margin-left: 10px"
              />
              <span class="sub-total">小计: ¥{{ item.subTotal || '0.00' }}</span>
              <el-button
                type="danger"
                size="small"
                circle
                @click="removeItem(index)"
                style="margin-left: 10px"
              >-</el-button>
            </div>
            <el-button type="primary" plain size="small" @click="addItem" style="margin-top: 10px">
              + 添加商品
            </el-button>
            <div class="total-amount">
              订单总金额: <span class="amount">¥{{ totalAmount }}</span>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog title="订单详情" v-model="detailVisible" width="700px">
      <el-descriptions :column="2" border v-if="detailData.order">
        <el-descriptions-item label="订单ID">{{ detailData.order.orderId }}</el-descriptions-item>
        <el-descriptions-item label="客户ID">{{ detailData.order.customerId }}</el-descriptions-item>
        <el-descriptions-item label="操作员ID">{{ detailData.order.userId }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ detailData.order.orderTime }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ detailData.order.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="支付状态">
          <el-tag :type="detailData.order.payStatus === 1 ? 'success' : 'warning'">
            {{ detailData.order.payStatus === 1 ? '已支付' : '未支付' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getOrderStatusType(detailData.order.orderStatus)">
            {{ getOrderStatusText(detailData.order.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailData.order.remark || '无' }}</el-descriptions-item>
      </el-descriptions>

      <h3 style="margin-top: 20px; margin-bottom: 10px;">商品明细</h3>
      <el-table :data="detailData.items" border stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="unitPrice" label="单价" width="100">
          <template #default="scope">¥{{ scope.row.unitPrice }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="subTotal" label="小计" width="100">
          <template #default="scope">¥{{ scope.row.subTotal }}</template>
        </el-table-column>
      </el-table>
      <div style="text-align: right; margin-top: 15px; font-size: 16px;">
        订单总金额: <span style="color: #f56c6c; font-weight: bold;">¥{{ detailData.order?.totalAmount }}</span>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import request from '../utils/request'

const searchForm = reactive({
  customerId: ''
})

const tableData = ref([])
const customerList = ref([])
const productList = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogVisible = ref(false)
const isAdd = ref(true)

// 订单详情
const detailVisible = ref(false)
const detailData = reactive({
  order: null,
  items: []
})

const formData = reactive({
  orderId: '',
  customerId: '',
  userId: null,
  orderTime: null,
  totalAmount: null,
  payStatus: 0,
  orderStatus: 0,
  remark: '',
  items: []
})

const formRules = {
  customerId: [
    { required: true, message: '请选择客户', trigger: 'change' }
  ],
  userId: [
    { required: true, message: '请输入操作员ID', trigger: 'blur' },
    { type: 'number', min: 1, message: '操作员ID必须大于0', trigger: 'blur' }
  ]
}

const formRef = ref(null)

// 计算总金额
const totalAmount = computed(() => {
  return formData.items.reduce((sum, item) => {
    return sum + (Number(item.subTotal) || 0)
  }, 0).toFixed(2)
})

const getOrderStatusText = (status) => {
  const statusMap = { 0: '待确认', 1: '已确认', 2: '已发货', 3: '已完成', 4: '已取消' }
  return statusMap[status] || '未知'
}

const getOrderStatusType = (status) => {
  const typeMap = { 0: 'warning', 1: 'info', 2: 'primary', 3: 'success', 4: 'danger' }
  return typeMap[status] || 'info'
}

// 查看订单详情
const viewDetail = (row) => {
  request.get(`/order/${row.orderId}`).then(res => {
    detailData.order = res.data
    detailData.items = res.data.items || []
    detailVisible.value = true
  }).catch(err => {
    console.error('加载详情失败:', err)
    alert('加载详情失败')
  })
}

// 加载订单列表
const loadData = () => {
  request.get('/order/list', {
    params: {
      customerId: searchForm.customerId,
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

// 加载客户列表
const loadCustomers = () => {
  request.get('/customer/list', {
    params: { pageNum: 1, pageSize: 100 }
  }).then(res => {
    customerList.value = res.data.list
  }).catch(err => {
    console.error('加载客户失败:', err)
  })
}

// 加载商品列表
const loadProducts = () => {
  request.get('/product/list', {
    params: { pageNum: 1, pageSize: 100 }
  }).then(res => {
    productList.value = res.data.list
  }).catch(err => {
    console.error('加载商品失败:', err)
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

// 新增商品行
const addItem = () => {
  formData.items.push({
    productId: '',
    productName: '',
    unitPrice: 0,
    quantity: 1,
    subTotal: 0
  })
}

// 删除商品行
const removeItem = (index) => {
  formData.items.splice(index, 1)
}

// 商品选择变化时，自动填充商品名称和单价
const onProductChange = (index) => {
  const item = formData.items[index]
  const product = productList.value.find(p => p.productId === item.productId)
  if (product) {
    item.productName = product.productName
    item.unitPrice = product.price
    calcSubTotal(index)
  }
}

// 计算小计
const calcSubTotal = (index) => {
  const item = formData.items[index]
  item.subTotal = (Number(item.unitPrice) * Number(item.quantity)).toFixed(2)
}

const openAddModal = () => {
  isAdd.value = true
  formData.orderId = ''
  formData.customerId = ''
  formData.userId = null
  formData.orderTime = null
  formData.totalAmount = null
  formData.payStatus = 0
  formData.orderStatus = 0
  formData.remark = ''
  formData.items = []
  // 如果客户和商品列表为空，先加载
  if (customerList.value.length === 0) loadCustomers()
  if (productList.value.length === 0) loadProducts()
  dialogVisible.value = true
}

const openEditModal = (row) => {
  isAdd.value = false
  formData.orderId = row.orderId
  formData.customerId = row.customerId
  formData.userId = row.userId
  formData.orderTime = row.orderTime
  formData.totalAmount = row.totalAmount
  formData.payStatus = row.payStatus
  formData.orderStatus = row.orderStatus
  formData.remark = row.remark || ''
  formData.items = []
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isAdd.value) {
        // 新增订单，提交包含商品列表的数据
        const submitData = {
          customerId: formData.customerId,
          userId: formData.userId,
          payStatus: formData.payStatus,
          orderStatus: formData.orderStatus,
          remark: formData.remark,
          items: formData.items.map(item => ({
            productId: item.productId,
            productName: item.productName,
            unitPrice: Number(item.unitPrice),
            quantity: Number(item.quantity)
          }))
        }
        request.post('/order', submitData).then(res => {
          alert(res.msg)
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('新增失败:', err)
          alert('新增失败: ' + (err.message || '未知错误'))
        })
      } else {
        // 编辑订单
        const submitData = {
          orderId: formData.orderId,
          customerId: formData.customerId,
          userId: formData.userId,
          totalAmount: formData.totalAmount,
          payStatus: formData.payStatus,
          orderStatus: formData.orderStatus,
          remark: formData.remark
        }
        request.put('/order', submitData).then(res => {
          alert(res.msg)
          dialogVisible.value = false
          loadData()
        }).catch(err => {
          console.error('更新失败:', err)
          alert('更新失败: ' + (err.message || '未知错误'))
        })
      }
    }
  })
}

const deleteItem = (row) => {
  if (confirm(`确定要删除订单「${row.orderId}」吗？`)) {
    request.delete(`/order/${row.orderId}`).then(res => {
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
.items-section { width: 100%; }
.item-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
}
.sub-total {
  margin-left: 10px;
  color: #e6a23c;
  font-weight: bold;
  min-width: 100px;
}
.total-amount {
  margin-top: 15px;
  padding: 10px;
  text-align: right;
  font-size: 16px;
  border-top: 2px solid #409eff;
}
.total-amount .amount {
  color: #f56c6c;
  font-weight: bold;
  font-size: 20px;
}
</style>