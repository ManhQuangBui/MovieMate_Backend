package com.moviemate.backend.common.utils;

public final class SoftDeleteUtils {

    private SoftDeleteUtils() {
    }

    /**
     * Bản ghi xóa mềm vẫn chiếm unique constraint trong DB (vd: tên rạp, tên phòng).
     * Đổi tên kèm id + timestamp (giới hạn đúng độ dài cột) để có thể tạo lại bản ghi trùng tên cũ.
     */
    public static String buildDeletedName(Integer id, String name, int maxLength) {
        String prefix = "del_" + id + "_" + System.currentTimeMillis() + "_";
        if (prefix.length() >= maxLength) {
            return prefix.substring(0, maxLength);
        }
        String safeName = name == null ? "" : name.trim();
        int remaining = maxLength - prefix.length();
        String trimmedName = safeName.length() > remaining
                ? safeName.substring(0, remaining)
                : safeName;
        return prefix + trimmedName;
    }
}
