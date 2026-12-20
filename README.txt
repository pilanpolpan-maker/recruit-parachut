Recruits Parachute (NeoForge 1.21.1)  [modId rpar]

ทำอะไร: recruit ใช้ร่ม createclothes:parachute ได้ เมื่อตกลงมาเกิน 10 บล็อก (deployFallDistance)
  - ร่มอยู่ช่องใดก็ได้ของ recruit: กระเป๋า + ช่องสวมใส่/ถือทุกช่อง (หมวก อก กางเกง รองเท้า มือหลัก มือรอง ฯลฯ)
  - ใช้ร่มที่ "ยังไม่เคยใช้" เท่านั้น (เหมือนผู้เล่น: ร่มที่ใช้แล้วใช้ซ้ำไม่ได้)
  - ไม่กางถ้าอยู่ในน้ำ / กำลังขี่พาหนะ / มีร่มเปิดอยู่แล้ว
  - ลงถึงพื้นหรือน้ำ: ร่มที่เปิดอยู่ถูกใช้ไป 1 อัน ผ้าร่มกับร่มหล่นที่จุดลงจอดตามกลไกเดิมของ Create Clothes

ที่มาของปัญหา (อ่านจากมอดต้นฉบับ):
  ParachuteItem.use() รับ Player เท่านั้น และ ParachuteEntity (เอนทิตีร่มที่ลดความเร็วตก) ตรวจ inventory "ของผู้เล่น" ทุก tick
  ถ้าตัวที่ผูกอยู่ไม่ใช่ผู้เล่นจะถอดร่มทิ้งทันที -> ใช้กับ recruit ตรงๆ ไม่ได้
ที่แก้:
  1) ParachuteGoal: ตรวจตกเกินระยะแล้วเลียนแบบ use() กางร่มให้ recruit
  2) ParachuteEntityMixin: hasOpenParachuteInInventory และ detach รองรับ recruit (ตัวอื่นใช้พฤติกรรมเดิม)
เบา: ปกติ goal เช็กแค่ onGround และ fallDistance ค้นกระเป๋าเฉพาะตอนตกเกินระยะ ไม่ล็อกแฟล็ก goal

ตั้งค่า: config/rpar-common.toml (deployFallDistance ค่าเริ่มต้น 10.0)
ต้องมี: Recruits 1.15.2+, Create Clothes 1.0 (createclothes)
Build: push ขึ้น GitHub แล้วดูแท็บ Actions -> Artifacts   ยังไม่ได้ compile/ทดสอบในเกม
ถ้าไม่ทำงาน: ค้น [rpar] ใน logs/latest.log
