package pro.sketchware.control.logic;

import com.besome.sketch.beans.BlockBean;

import java.util.ArrayList;
import java.util.Map.Entry;

import a.a.a.Jx;
import a.a.a.jC;
import a.a.a.jq;

public class PermissionManager {

    private final String javaName;
    private final String sc_id;
    public boolean hasPermission = false;

    public PermissionManager(String id, String javaName) {
        this.javaName = javaName;
        sc_id = id;
    }

    private ArrayList<String> addedPermissions() {
        ArrayList<String> permList = new ArrayList<>();
        for (Entry<String, ArrayList<BlockBean>> blocks : jC.a(sc_id).b(javaName).entrySet()) {
            for (BlockBean block : blocks.getValue()) {
                if (block.opCode.equals("addPermission")) {
                    String firstParam = block.parameters.get(0);
                    if (!firstParam.trim().isEmpty()) {
                        if (firstParam.startsWith("Manifest")) {
                            permList.add(firstParam);
                        } else {
                            permList.add("Manifest.permission." + firstParam);
                        }
                    }
                }
            }
        }
        return permList;
    }

    private String permissionName(String permission) {
        String normalized = permission.trim();
        if (normalized.startsWith("Manifest.permission.")) {
            normalized = normalized.substring("Manifest.permission.".length());
        }
        if (normalized.startsWith("android.permission.")) {
            normalized = normalized.substring("android.permission.".length());
        }
        if (normalized.startsWith("\"android.permission.") && normalized.endsWith("\"")) {
            normalized = normalized.substring("\"android.permission.".length(), normalized.length() - 1);
        }
        return normalized;
    }

    private String normalizePermissionExpression(String permission) {
        String name = permissionName(permission);
        return switch (name) {
            case "POST_NOTIFICATIONS",
                 "READ_MEDIA_IMAGES",
                 "READ_MEDIA_VIDEO",
                 "READ_MEDIA_AUDIO",
                 "READ_MEDIA_VISUAL_USER_SELECTED" -> "\"android.permission." + name + "\"";
            default -> permission.startsWith("Manifest") ? permission : "Manifest.permission." + name;
        };
    }

    private int minSdkForPermission(String permission) {
        return switch (permissionName(permission)) {
            case "POST_NOTIFICATIONS",
                 "READ_MEDIA_IMAGES",
                 "READ_MEDIA_VIDEO",
                 "READ_MEDIA_AUDIO" -> 33;
            case "READ_MEDIA_VISUAL_USER_SELECTED" -> 34;
            default -> 23;
        };
    }

    private String formatPermission(boolean isAppCompat, String permission) {
        String permissionExpression = normalizePermissionExpression(permission);
        if (isAppCompat) {
            return sdkGuard(permission) + "ContextCompat.checkSelfPermission(this, " + permissionExpression + ") == PackageManager.PERMISSION_DENIED";
        } else {
            return sdkGuard(permission) + "checkSelfPermission(" + permissionExpression + ") == PackageManager.PERMISSION_DENIED";
        }
    }

    private String sdkGuard(String permission) {
        int minSdk = minSdkForPermission(permission);
        return minSdk > 23 ? "Build.VERSION.SDK_INT >= " + minSdk + " && " : "";
    }

    private void addPermissionRequest(boolean isAppCompat, ArrayList<String> checkPerm, ArrayList<String> reqPerm, String permission) {
        checkPerm.add(formatPermission(isAppCompat, permission));
        reqPerm.add(normalizePermissionExpression(permission));
    }

    private void addReqPermission(boolean isAppCompat, ArrayList<String> checkPerm, ArrayList<String> reqPerm) {
        for (String permission : addedPermissions()) {
            addPermissionRequest(isAppCompat, checkPerm, reqPerm, permission);
        }
    }

    private void removePermission(boolean isAppCompat, ArrayList<String> checkPerm, ArrayList<String> reqPerm) {
        for (Entry<String, ArrayList<BlockBean>> blocks : jC.a(sc_id).b(javaName).entrySet()) {
            for (BlockBean block : blocks.getValue()) {
                if (block.opCode.equals("removePermission") && !block.parameters.get(0).trim().isEmpty()) {
                    String permission = block.parameters.get(0).startsWith("Manifest") ? block.parameters.get(0) : ("Manifest.permission." + block.parameters.get(0));
                    checkPerm.remove(formatPermission(isAppCompat, permission));
                    reqPerm.remove(normalizePermissionExpression(permission));
                }
            }
        }
    }

    public boolean hasNewPermission() {
        return !addedPermissions().isEmpty();
    }

    public String writePermission(boolean isAppCompat, int var1) {
        ArrayList<String> checkPerm = new ArrayList<>();
        ArrayList<String> addPerm = new ArrayList<>();
        StringBuilder permissionCode = new StringBuilder();

        addReqPermission(isAppCompat, checkPerm, addPerm);

        if (isAppCompat) {
            if ((var1 & jq.PERMISSION_CALL_PHONE) == jq.PERMISSION_CALL_PHONE) {
                addPermissionRequest(true, checkPerm, addPerm, "Manifest.permission.CALL_PHONE");
            }
            if ((var1 & jq.PERMISSION_CAMERA) == jq.PERMISSION_CAMERA) {
                addPermissionRequest(true, checkPerm, addPerm, "Manifest.permission.CAMERA");
            }
            if ((var1 & jq.PERMISSION_READ_EXTERNAL_STORAGE) == jq.PERMISSION_READ_EXTERNAL_STORAGE) {
                addPermissionRequest(true, checkPerm, addPerm, "Manifest.permission.READ_EXTERNAL_STORAGE");
            }
            if ((var1 & jq.PERMISSION_WRITE_EXTERNAL_STORAGE) == jq.PERMISSION_WRITE_EXTERNAL_STORAGE) {
                addPermissionRequest(true, checkPerm, addPerm, "Manifest.permission.WRITE_EXTERNAL_STORAGE");
            }
            if ((var1 & jq.PERMISSION_RECORD_AUDIO) == jq.PERMISSION_RECORD_AUDIO) {
                addPermissionRequest(true, checkPerm, addPerm, "Manifest.permission.RECORD_AUDIO");
            }
            if ((var1 & jq.PERMISSION_ACCESS_FINE_LOCATION) == jq.PERMISSION_ACCESS_FINE_LOCATION) {
                addPermissionRequest(true, checkPerm, addPerm, "Manifest.permission.ACCESS_FINE_LOCATION");
            }
            if ((var1 & jq.PERMISSION_POST_NOTIFICATIONS) == jq.PERMISSION_POST_NOTIFICATIONS) {
                addPermissionRequest(true, checkPerm, addPerm, "POST_NOTIFICATIONS");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_IMAGES) == jq.PERMISSION_READ_MEDIA_IMAGES) {
                addPermissionRequest(true, checkPerm, addPerm, "READ_MEDIA_IMAGES");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_VIDEO) == jq.PERMISSION_READ_MEDIA_VIDEO) {
                addPermissionRequest(true, checkPerm, addPerm, "READ_MEDIA_VIDEO");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_AUDIO) == jq.PERMISSION_READ_MEDIA_AUDIO) {
                addPermissionRequest(true, checkPerm, addPerm, "READ_MEDIA_AUDIO");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED) == jq.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED) {
                addPermissionRequest(true, checkPerm, addPerm, "READ_MEDIA_VISUAL_USER_SELECTED");
            }
            removePermission(true, checkPerm, addPerm);

            if (!checkPerm.isEmpty() && !addPerm.isEmpty()) {
                permissionCode.append("if (");

                for (int i = 0; i < checkPerm.size(); i++) {
                    if (i != 0) permissionCode.append("\r\n|| ");
                    permissionCode.append(checkPerm.get(i));
                }

                permissionCode.append(") {" + Jx.EOL + "ActivityCompat.requestPermissions(this, new String[] {");

                for (int i = 0; i < addPerm.size(); i++) {
                    if (i != 0) permissionCode.append(", ");
                    permissionCode.append(addPerm.get(i));
                }

                permissionCode.append("}, 1000);" + Jx.EOL +
                        "} else {" + Jx.EOL +
                        "initializeLogic();" + Jx.EOL +
                        "}" + Jx.EOL);
            }

        } else {
            if ((var1 & jq.PERMISSION_CALL_PHONE) == jq.PERMISSION_CALL_PHONE) {
                addPermissionRequest(false, checkPerm, addPerm, "Manifest.permission.CALL_PHONE");
            }
            if ((var1 & jq.PERMISSION_CAMERA) == jq.PERMISSION_CAMERA) {
                addPermissionRequest(false, checkPerm, addPerm, "Manifest.permission.CAMERA");
            }
            if ((var1 & jq.PERMISSION_READ_EXTERNAL_STORAGE) == jq.PERMISSION_READ_EXTERNAL_STORAGE) {
                addPermissionRequest(false, checkPerm, addPerm, "Manifest.permission.READ_EXTERNAL_STORAGE");
            }
            if ((var1 & jq.PERMISSION_WRITE_EXTERNAL_STORAGE) == jq.PERMISSION_WRITE_EXTERNAL_STORAGE) {
                addPermissionRequest(false, checkPerm, addPerm, "Manifest.permission.WRITE_EXTERNAL_STORAGE");
            }
            if ((var1 & jq.PERMISSION_RECORD_AUDIO) == jq.PERMISSION_RECORD_AUDIO) {
                addPermissionRequest(false, checkPerm, addPerm, "Manifest.permission.RECORD_AUDIO");
            }
            if ((var1 & jq.PERMISSION_ACCESS_FINE_LOCATION) == jq.PERMISSION_ACCESS_FINE_LOCATION) {
                addPermissionRequest(false, checkPerm, addPerm, "Manifest.permission.ACCESS_FINE_LOCATION");
            }
            if ((var1 & jq.PERMISSION_POST_NOTIFICATIONS) == jq.PERMISSION_POST_NOTIFICATIONS) {
                addPermissionRequest(false, checkPerm, addPerm, "POST_NOTIFICATIONS");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_IMAGES) == jq.PERMISSION_READ_MEDIA_IMAGES) {
                addPermissionRequest(false, checkPerm, addPerm, "READ_MEDIA_IMAGES");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_VIDEO) == jq.PERMISSION_READ_MEDIA_VIDEO) {
                addPermissionRequest(false, checkPerm, addPerm, "READ_MEDIA_VIDEO");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_AUDIO) == jq.PERMISSION_READ_MEDIA_AUDIO) {
                addPermissionRequest(false, checkPerm, addPerm, "READ_MEDIA_AUDIO");
            }
            if ((var1 & jq.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED) == jq.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED) {
                addPermissionRequest(false, checkPerm, addPerm, "READ_MEDIA_VISUAL_USER_SELECTED");
            }
            removePermission(false, checkPerm, addPerm);

            if (!checkPerm.isEmpty() && !addPerm.isEmpty()) {
                permissionCode.append("if (Build.VERSION.SDK_INT >= 23) {" + Jx.EOL + "if (");

                for (int i = 0; i < checkPerm.size(); i++) {
                    if (i != 0) permissionCode.append(Jx.EOL + "||");
                    permissionCode.append(checkPerm.get(i));
                }

                permissionCode.append(") {" + Jx.EOL + "requestPermissions(new String[] {");

                for (int i = 0; i < addPerm.size(); i++) {
                    if (i != 0) permissionCode.append(", ");
                    permissionCode.append(addPerm.get(i));
                }

                permissionCode.append("}, 1000);" + Jx.EOL +
                        "} else {" + Jx.EOL +
                        "initializeLogic();" + Jx.EOL +
                        "}" + Jx.EOL +
                        "} else {" + Jx.EOL +
                        "initializeLogic();" + Jx.EOL +
                        "}" + Jx.EOL);
            }
        }

        hasPermission = !checkPerm.isEmpty() || !addPerm.isEmpty();

        if (permissionCode.toString().trim().isEmpty()) {
            return "initializeLogic();" + Jx.EOL;
        } else {
            return Jx.EOL + permissionCode;
        }
    }
}
