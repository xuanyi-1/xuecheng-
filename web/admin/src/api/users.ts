import { createAPI } from '@/utils/request'
import { IUserLogin } from '@/entity/user-login'

// 登录
export async function login(
  username: string,
  password: string
): Promise<IUserLogin> {
  const { data } = await createAPI('/auth/organization/login', 'post', undefined, { username, password })
  return data
}
