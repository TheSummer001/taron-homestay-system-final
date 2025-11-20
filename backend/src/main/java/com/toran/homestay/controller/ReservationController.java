package com.toran.homestay.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toran.homestay.common.R;
import com.toran.homestay.entity.DTO.ReservationCreateDTO;
import com.toran.homestay.entity.Reservation;
import com.toran.homestay.service.IReservationService;
import com.toran.homestay.util.JwtUtil;
import com.toran.homestay.util.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:42
 * 描述:
 */

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    @Autowired
    private IReservationService reservationService;

    @Autowired
    private JwtUtil jwtUtil; // 注入 JwtUtil

    /**
     * 实际的认证逻辑实现：从请求头中解析用户ID
     * @param authorizationHeader Authorization header value, e.g., "Bearer eyJ..."
     * @return 当前用户ID
     */
    private Long getCurrentUserId(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Authentication Required: Missing Bearer token.");
        }

        // 提取 Token 字符串
        String token = authorizationHeader.substring(7);

        // 使用 JwtUtil 解析用户ID
        Long userId = jwtUtil.getUserIdFromToken(token);

        if (userId == null) {
            // 解析失败（Token 过期或签名无效）
            throw new RuntimeException("Authentication Required: Invalid or expired token.");
        }
        return userId;
    }

    /**
     * 接口 1: 创建预约订单 (POST /api/v1/reservations)
     */
    @PostMapping
    public R<Reservation> createReservation(
            // 接收 Authorization 请求头，前端需要传入，例如：Authorization: Bearer fake-token-1
            @RequestHeader(value = "Authorization") String authorizationHeader,
            @RequestBody ReservationCreateDTO createDTO) {

        try {
            Long userId = getCurrentUserId(authorizationHeader); // 获取用户ID
            Reservation reservation = reservationService.createReservation(createDTO, userId);
            return R.success("预约成功", reservation);
        } catch (IllegalArgumentException e) {
            return R.error(40004, e.getMessage());
        } catch (RuntimeException e) {
            // 捕获未授权异常
            return R.error(40100, e.getMessage());
        } catch (Exception e) {
            return R.error(40005, "预订失败：" + e.getMessage());
        }
    }

    /**
     * 接口 2: 我的历史订单 (GET /api/v1/reservations)
     */
    @GetMapping
    public R<Page<Reservation>> listUserReservations(
            @RequestHeader(value = "Authorization") String authorizationHeader,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        try {
            Long userId = getCurrentUserId(authorizationHeader); // 获取用户ID
            Page<Reservation> page = reservationService.getUserReservations(userId, pageNum, pageSize);
            return R.success("获取历史订单成功", page);
        } catch (RuntimeException e) {
            return R.error(40100, e.getMessage());
        }
    }

    /**
     * 接口 3: 取消订单
     * POST /api/v1/reservations/{id}/cancel
     */
    @PostMapping("/{id}/cancel")
    public R<Void> cancelReservation(
            @RequestHeader(value = "Authorization") String authorizationHeader,
            @PathVariable("id") Long reservationId) {

        try {
            Long userId = getCurrentUserId(authorizationHeader); // 获取用户ID
            reservationService.cancelReservation(reservationId, userId);
            return R.success("订单取消成功", null);
        }  catch (RuntimeException e) {
            return R.error(40100, e.getMessage());
        } catch (Exception e) {
            return R.error(40006, "取消订单失败：" + e.getMessage());
        }
    }

    /**
     * 接口 4: 删除订单记录 (DELETE /api/v1/reservations/{id})
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteReservation(
            @RequestHeader(value = "Authorization") String authorizationHeader,
            @PathVariable("id") Long reservationId) {

        try {
            Long userId = getCurrentUserId(authorizationHeader); // 获取用户ID

            if (reservationService.deleteReservation(reservationId, userId)) {
                return R.success("订单记录删除成功", null);
            } else {
                return R.error(40007, "订单记录删除失败，可能订单不存在或未处于可删除状态(如未取消)");
            }
        } catch (RuntimeException e) {
            return R.error(40100, e.getMessage());
        }
    }
}