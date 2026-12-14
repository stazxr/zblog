import { send } from './management'

export const queryCategoryTree = params => send({ url:'categories/queryCategoryTree', params })
export const queryFirstCategoryList = params => send({ url:'categories/queryFirstCategoryList', params })
export const queryCategoryDetail = params => send({ url:'categories/queryCategoryDetail', params })
export const addCategory = params => send({ url:'categories/addCategory', method:'post', data:params })
export const editCategory = params => send({ url:'categories/editCategory', method:'post', data:params })
export const deleteCategory = params => send({ url:'categories/deleteCategory', method:'post', data:new URLSearchParams(params) })
export const pageTagList = params => send({ url:'tags/pageList', params })
export const queryTagDetail = params => send({ url:'tags/queryTagDetail', params })
export const addTag = params => send({ url:'tags/addTag', method:'post', data:params })
export const editTag = params => send({ url:'tags/editTag', method:'post', data:params })
export const deleteTag = params => send({ url:'tags/deleteTag', method:'post', data:new URLSearchParams(params) })
