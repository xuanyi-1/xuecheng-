<template>
  <el-dialog title="课程教师" :visible.sync="syncDialogVisible">
    <div class="form-dialog">
      <el-form ref="form" :model="teacherData" :rules="rules" label-width="120px">
        <el-form-item label="教师姓名：" prop="teacherName">
          <el-input v-model="teacherData.teacherName"></el-input>
        </el-form-item>
        <el-form-item label="教师职位：" prop="position">
          <el-input v-model="teacherData.position"></el-input>
        </el-form-item>
        <el-form-item label="教师简介：" prop="introduction">
          <el-input v-model="teacherData.introduction" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="教师照片：" prop="photograph">
          <el-input v-model.trim="teacherData.photograph" placeholder="可选，输入照片地址" />
        </el-form-item>
      </el-form>
    </div>
    <div slot="footer">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">提交</el-button>
    </div>
  </el-dialog>
</template>

<style lang="scss" scoped>
// .form-dialog {
//   text-align: center;
//   min-height: 80px;
//   width: 90%;
// }
</style>

<script lang="ts">
import { Component, Prop, PropSync, Vue } from 'vue-property-decorator'
import { submitTeacher } from '@/api/courses'
import { ICourseTeacherList } from '@/entity/course-add-teacher'
import { ElForm } from 'element-ui/types/form'

@Component({
  name: 'SaveTeacherDialog'
})
export default class extends Vue {
  @PropSync('dialogVisible', { type: Boolean, default: false })
  syncDialogVisible!: boolean

  @Prop()
  private teacherData!: ICourseTeacherList
  private saving = false

  // 验证规则
  private rules = {
    teacherName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
    position: [
      {
        required: true,
        message: '请输入职位',
        trigger: 'blur'
      }
    ]
    // introduction: [
    //   { required: true, message: '请输入教师简介', trigger: 'change' }
    // ]
  }
  public validateForm(): Promise<boolean> {
    return new Promise(resolve => {
      let form: ElForm = this.$refs['form'] as ElForm
      form.validate(valid => resolve(valid))
    })
  }

  handleCancel() {
    this.syncDialogVisible = false
  }
  async handleSubmit() {
    if (this.saving) return
    this.saving = true
    try {
      if (!(await this.validateForm())) return
      await submitTeacher(this.teacherData)
      this.syncDialogVisible = false
      this.$emit('complete')
    } catch {
      // 请求拦截器负责提示业务错误。
    } finally {
      this.saving = false
    }
  }
}
</script>
