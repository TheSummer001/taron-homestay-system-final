import request from '../utils/request';

/**
 * 获取民宿列表 (分页 + 搜索)
 * @param {object} params - { pageNum, pageSize, destination, keyword }
 */
export function getHomestayList(params) {
    return request({
        url: '/homestays',
        method: 'get',
        params // Axios 会自动将对象转换为查询字符串 ?pageNum=1&...
    });
}

/**
 * 获取民宿详情 (包含房型列表)
 * @param {number|string} id - 民宿ID
 */
export function getHomestayDetail(id) {
    return request({
        url: `/homestays/${id}`,
        method: 'get'
    });
}