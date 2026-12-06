/**
 * 数据字典
 */
export interface SystemDictionary {
	/**
	 * 数据字典代码
	 */
	code: string;
	/**
	 * id标识
	 */
	dicId: number;
	/**
	 * JSON 字符串，数组元素形如 {"code":"200002","desc":"录播"}
	 */
	itemValues: string;
	/**
	 * 数据字典名称
	 */
	name: string;
}
