
<template>
  <div class="hello">
    <h1>{{ msg }}</h1>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'HelloWorld',
  data() {
    return {
      msg: '等待后端响应...'
    }
  },
  created() {
    // 页面加载完成后自动调用接口
    axios.get('/api/test/hello')
      .then(res => {
        // 请求成功：把后端返回的数据赋值给 msg，页面会自动更新
        this.msg = res.data
      })
      .catch(err => {
        // 请求失败：打印错误信息，方便排查问题
        console.error('接口调用失败：', err)
        this.msg = '请求失败，请检查后端是否启动'
      })
  }
}
</script>