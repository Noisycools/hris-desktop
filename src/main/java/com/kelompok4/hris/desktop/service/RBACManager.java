package com.kelompok4.hris.desktop.service;

import com.kelompok4.hris.desktop.dao.RoleDAO;
import com.kelompok4.hris.desktop.models.Permission;
import com.kelompok4.hris.desktop.models.User;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RBACManager {

    private static RBACManager instance;
    private final RoleDAO roleDAO;

    private RBACManager() {
        this.roleDAO = new RoleDAO();
    }

    public static synchronized RBACManager getInstance() {
        if (instance == null) {
            instance = new RBACManager();
        }
        return instance;
    }

    public boolean hasPermission(User user, String permissionName) {
        if (user == null) return false;
        List<Permission> perms = roleDAO.getPermissionsForRoleByName(user.getRole());
        for (Permission p : perms) {
            if (p.getName().equals(permissionName)) return true;
        }
        return false;
    }

    public boolean hasAnyPermission(User user, String... permissionNames) {
        for (String perm : permissionNames) {
            if (hasPermission(user, perm)) return true;
        }
        return false;
    }

    public boolean hasAllPermissions(User user, String... permissionNames) {
        for (String perm : permissionNames) {
            if (!hasPermission(user, perm)) return false;
        }
        return true;
    }

    public Set<String> getPermissionNames(User user) {
        Set<String> names = new HashSet<>();
        if (user == null) return names;
        List<Permission> perms = roleDAO.getPermissionsForRoleByName(user.getRole());
        for (Permission p : perms) {
            names.add(p.getName());
        }
        return names;
    }
}
