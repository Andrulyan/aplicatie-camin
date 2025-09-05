# 📱 **DEEP LINKS GUIDE - APLICAȚIE CĂMIN**

## 🎯 **PREZENTARE GENERALĂ**

Aplicația acceptă acum **2 tipuri de link-uri**:
- 🔗 **Deep Links** - pentru navigare internă (`camin://app/...`)
- 🌐 **Link-uri externe** - pentru resurse externe (planuri cămin)

---

## 🔗 **DEEP LINKS - NAVIGARE INTERNĂ**

### **Sintaxa:**
```
camin://app/[modul]/[submodul]
```

### **📋 LINK-URI DISPONIBILE:**

#### **👤 STUDENT:**
```bash
camin://app/profile          # → ProfileActivity
camin://app/preferences      # → PreferencesActivity  
camin://app/housing          # → HousingRequestActivity
camin://app/room             # → MyRoomActivity
camin://app/contracts        # → ContractsActivity
camin://app/payments         # → PaymentsActivity
camin://app/feed             # → FeedActivity (evenimente)
camin://app/events           # → FeedActivity (alias)
camin://app/directory        # → DirectoryActivity
```

#### **👨‍💼 ADMIN:**
```bash
camin://app/admin            # → AdminDashboardActivity
camin://app/admin/dashboard  # → AdminDashboardActivity
camin://app/admin/students   # → StudentManagementActivity
camin://app/admin/rooms      # → RoomManagementActivity
camin://app/admin/dorms      # → DormManagementActivity
```

---

## 🌐 **LINK-URI EXTERNE (PLANURI CĂMIN)**

### **Ce fac:**
- **Se deschid în browser** sau aplicația Google Drive
- **Nu se deschid în aplicația cămin** (corect!)
- **Implementare via Intent.ACTION_VIEW**

### **Exemple:**
```java
// Implementat în AddEditDormDialog.java:
String planLink = "https://drive.google.com/drive/folders/1qAl9k6rsRygE0t6Hg0kctOQZX3LzvLIX";
Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(planLink));
context.startActivity(browserIntent);
```

---

## 🧪 **TESTARE DEEP LINKS**

### **1. ADB (Android Debug Bridge):**
```bash
# Testare deep link student
adb shell am start -W -a android.intent.action.VIEW -d "camin://app/profile" com.proiect.camin

# Testare deep link admin
adb shell am start -W -a android.intent.action.VIEW -d "camin://app/admin/students" com.proiect.camin

# Testare deep link payments
adb shell am start -W -a android.intent.action.VIEW -d "camin://app/payments" com.proiect.camin
```

### **2. Din cod (de exemplu, într-o notificare):**
```java
// Notificare push → deschide plăți
Intent deepLinkIntent = new Intent(Intent.ACTION_VIEW);
deepLinkIntent.setData(Uri.parse("camin://app/payments"));
deepLinkIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
context.startActivity(deepLinkIntent);
```

### **3. Din browser (pentru testare):**
```html
<!-- Link HTML care deschide aplicația -->
<a href="camin://app/profile">Deschide Profil în Aplicație</a>
```

---

## 🔐 **SECURITATE ȘI PERMISIUNI**

### **Verificări implementate:**
```java
// În DashboardActivity.java:
case "admin":
    if ("ADMIN".equals(tokenStore.getUserRole())) {
        handleAdminDeepLink(segments);
    } else {
        Toast.makeText(this, "Nu aveți permisiuni de admin", Toast.LENGTH_SHORT).show();
    }
    break;
```

### **Protecții:**
- ✅ **Verificare rol** - deep link-urile admin doar pentru admini
- ✅ **Exception handling** - deep link-uri invalide nu crapă app-ul
- ✅ **Logging** - toate deep link-urile sunt înregistrate în loguri

---

## 🛠️ **IMPLEMENTARE TEHNICĂ**

### **AndroidManifest.xml:**
```xml
<intent-filter>  <!-- ❌ NO android:autoVerify="true" -->
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="camin" android:host="app" />
</intent-filter>
```

### **DashboardActivity.java:**
```java
private void handleDeepLinks() {
    Intent intent = getIntent();
    Uri data = intent.getData();
    
    if (data != null && "camin".equals(data.getScheme()) && "app".equals(data.getHost())) {
        String path = data.getPath();
        if (path != null) {
            navigateToDeepLink(path);
        }
    }
}
```

---

## 📋 **FOLOSIRE ÎN NOTIFICĂRI PUSH**

### **Exemple Firebase Cloud Messaging:**
```json
{
  "notification": {
    "title": "Plată restantă",
    "body": "Aveți o plată în restanță pentru luna octombrie"
  },
  "data": {
    "click_action": "camin://app/payments"
  }
}
```

```json
{
  "notification": {
    "title": "Eveniment nou",
    "body": "Turneu de fotbal în weekend"  
  },
  "data": {
    "click_action": "camin://app/events"
  }
}
```

---

## ✅ **SUMARUL IMPLEMENTĂRII**

| **Tip Link** | **Scop** | **Implementare** | **Status** |
|--------------|----------|------------------|------------|
| **Deep Links** | Navigare internă în app | `camin://app/...` | ✅ **FUNCȚIONAL** |
| **Link-uri externe** | Resurse externe (planuri) | `https://drive.google.com/...` | ✅ **FUNCȚIONAL** |
| **Securitate** | Verificare permisiuni | Role-based access | ✅ **IMPLEMENTAT** |
| **Logging** | Debug și monitoring | Android Log.d | ✅ **ACTIV** |

**🎉 Ambele sisteme funcționează independent și complementar!**
