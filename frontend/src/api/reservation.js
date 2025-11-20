import request from '../utils/request';

/**
 * 接口 1: 创建预约订单
 * POST /api/v1/reservations
 * @param {object} data - 订单创建DTO
 */
export function createReservation(data) {
    return request({
        url: '/reservations',
        method: 'post',
        data
    });
}

/**
 * 接口 2: 获取用户的历史订单列表（分页）
 * GET /api/v1/reservations
 * @param {object} params - { pageNum, pageSize }
 */
export function getUserReservations(params) {
    return request({
        url: '/reservations',
        method: 'get',
        params
    });
}

/**
 * 接口 3: 取消订单
 * POST /api/v1/reservations/{id}/cancel
 * @param {number|string} reservationId - 订单ID
 */
export function cancelReservation(reservationId) {
    return request({
        url: `/reservations/${reservationId}/cancel`,
        method: 'post'
    });
}

/**
 * 接口 4: 删除订单记录
 * DELETE /api/v1/reservations/{id}
 * @param {number|string} reservationId - 订单ID
 */
export function deleteReservation(reservationId) {
    return request({
        url: `/reservations/${reservationId}`,
        method: 'delete'
    });
}