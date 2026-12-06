<template>
  <div></div>
</template>

<script lang="ts">
import Vue from 'vue'

export default Vue.extend({
  name: 'app',
  created() {
    this.$router.push('/organization/course-list')
  }
})
</script>

<style lang="scss" scoped>

</style>
