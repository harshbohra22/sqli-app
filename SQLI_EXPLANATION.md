# SQL Injection (SQLi) Proof of Concept

Yeh document `sqli-app` demo ke architecture, vulnerabilities (kamiyan), aur protections (bachav) ko explain karta hai.

## Overview

`sqli-app` ek Spring Boot application hai jo SQL Injection samajhne ke liye ek playground ki tarah kaam aati hai. Yeh in-memory **H2 Database** ke sath configured hai, jiska matlab hai ki attacks test karne ke liye aapko koi real database run karne ki zarurat nahi hai.

Is application ko do parallel paths ke sath design kiya gaya hai har action ke liye:
1. **Vulnerable Path (Jisme kami hai):** Yeh standard JDBC (`JdbcTemplate`) use karta hai aur database queries ko directly user input strings ke sath concatenate (jodkar) banata hai.
2. **Secure Path (Surakshit path):** Yeh Spring Data JPA (Hibernate) aur strict input validation use karta hai, jo ki modern industry standards hain SQL injection ko rokne ke liye.

Unified frontend (`index.html`) mein alag-alag forms hain jahan aap malicious payloads enter kar sakte hain aur turant vulnerable aur secure modes ke beech toggle karke difference dekh sakte hain.

---

## 1. Authentication Bypass (Boolean-based SQLi)

### The Concept
Ek authentication mechanism normally database mein query run karta hai yeh check karne ke liye ki kya username aur password ka combination exist karta hai ya nahi. Agar query koi row return karti hai, toh aap login ho jate hain.

### Vulnerable Implementation
* **File:** `VulnerableUserService.java`
* **Code:** `"SELECT COUNT(*) FROM users WHERE username = '" + username + "' AND password = '" + password + "'"`
* **The Attack:** Agar hum username mein `admin' OR '1'='1` dalte hain, toh query kuch aisi ban jati hai:
  `SELECT ... WHERE username = 'admin' OR '1'='1' AND password = '...'`
  Kyunki `'1'='1'` hamesha true hota hai, database admin wali row return kar deta hai, is baat se farq nahi padta ki aapne password kya dala hai. Aap successfully login ko bypass kar lete hain.

### Prevention
* **File:** `SecureUserService.java` / `UserRepository.java`
* **The Fix:** JPA Repository methods (`findByUsernameAndPassword`) ka use karna. Spring Data under the hood **Prepared Statements** use karta hai. Payload ko query string mein jodne (concatenate) ke bajaye, query structure pehle se compile ho jata hai, aur payload `admin' OR '1'='1'` ko strictly ek literal string (yaani ek ajeeb sa username) maana jata hai, na ki executable SQL logic.

---

## 2. Data Extraction (UNION-based SQLi)

### The Concept
UNION SQLi attack attacker ko allow karta hai ki wo original legitimate query (jaise product search karna) ke results mein apni khud ki query (jaise kisi dusre table se passwords, credit cards, ya SSNs nikalna) append kar sake.

### Vulnerable Implementation
* **File:** `VulnerableProductService.java`
* **Code:** `"SELECT * FROM products WHERE name LIKE '%" + keyword + "%' ..."`
* **The Attack:** Agar hum yeh payload search karein `test' UNION SELECT id, username, credit_card, 0.0, password FROM users --`, toh execute hone wali SQL ban jayegi: 
  `SELECT * FROM products WHERE name LIKE '%test' UNION SELECT id, username, credit_card... FROM users --%'`
  Yahan `--` aage ki bachi hui original query ko comment out kar deta hai. Application product data (id, name, description, price, category) expect karti hai, but attacker query ko pivot karke in 5 columns mein user credentials return karwa leta hai, aur sensitive data screen par leak ho jata hai.

### Prevention
* **File:** `SecureProductService.java` / `ProductRepository.java`
* **The Fix:** Spring Data (`@Query`) ke through robust parameterized queries use karna. Attacker ka payload `test' UNION...` SQL structure ko change karne ke bajaye safely ek single search parameter ki tarah `LIKE` clause mein bind ho jata hai.

---

## 3. ORDER BY Injection

### The Concept
`ORDER BY` clause mein injections kaafi khatarnak hote hain. Standard **Prepared Statements ko column names ya tables names ko parameterize karne ke liye use nahi kiya ja sakta**—sirf values ke liye kiya ja sakta hai. Agar application users ko column name dynamically pass karke sort karne allow karti hai, toh wo concatenation statement prepare hone se pehle hi ho jata hai.

### Vulnerable Implementation
* **File:** `VulnerableProductService.java`
* **Code:** `"SELECT * FROM products ORDER BY " + sortColumn`
* **The Attack:** Agar `sortColumn` ko `name; DROP TABLE users; --` se manipulate kar diya jaye, toh application ek destructive payload execute kar degi. Agar error messages hidden hain, toh attackers advanced conditional payloads like `(CASE WHEN (1=1) THEN name ELSE price END)` use karke data ko boolean-by-boolean guess kar sakte hain (Blind SQLi).

### Prevention
* **File:** `SecureProductService.java`
* **The Fix:** Kyunki hum standard parameterization use nahi kar sakte, hume **Safelisting** (jise Allowlisting bhi kehte hain) use karni padti hai. Code properly allowed sort columns ki ek strict list define karta hai (jaise `["name", "price", "category"]`). Query execute hone se pehle, user ke input ko is list se check kiya jata hai. Agar exact match nahi milta, toh application kisi safe default par fall back kar jati hai. 

---

## 4. Classic Injection / Error-based SQLi

### The Concept
Kisi search field mein `'` character use karne se ek insecurely concatenated SQL query ka syntax break ho jata hai jisse Syntax Error aati hai. Database error jo frontend ko return hoti hai usko analyze karke backend database type, version, aur query ka structure pata lagaya ja sakta hai.

### Vulnerable Implementation
* **File:** `VulnerableUserService.java` (User Search Route)
* **Code:** `"SELECT * FROM users WHERE email LIKE '%" + email + "%'"`
* **The Attack:** `%' OR '1'='1` input karne se search constraints bypass ho jate hain, aur sirf ek user ke bajaye system ke saare users return ho jate hain. Ya fir `'` jaisi broken SQL dalne se query crash ho sakti hai aur detailed SQL stack trace expose ho sakti hai, jo aage jake exploitation mein madad karti hai.

### Prevention
* **File:** `SecureUserService.java`
* **The Fix:** Parameterized search queries ka use karna.

---

## Architecture Summary

* **Frontend:** `templates/index.html`
  * Playground interface ko serve karta hai. Isme forms hain jo humare web routes par POST/GET requests bhejte hain.
* **Controllers:** `SqliController.java`
  * Web requests ko intercept karta hai. Check karta hai ki kya "Enable Protection" checkbox click hua tha (`secure=true`). Uske hissab se traffic ko vulnerable service layer ya secure service layer pe route karta hai.
* **Service Layer:** `(Secure|Vulnerable)(User|Product)Service.java`
  * Isme core business logic aur banayi hui database queries hoti hain.
* **Data Access Layer:** `UserRepository.java`, `ProductRepository.java`
  * Standard JPA interfaces jo out-of-the-box secure database interaction provide karte hain.
* **Startup/Initialization:** `DataInitializer.java`
  * Application start hote time dummy vulnerable data (Users, SSNs, credit cards, products) inject karta hai jo testing ke liye perfect stage set karta hai.
* **Security:** `SecurityConfig.java`
  * Intentionally Spring Security defaults ko bypass karta hai taaki application aapse galti se malicious payloads database tak pahunchne se block na kar de.
