# Phương pháp J48

J48 là bản cài đặt C4.5 có cắt tỉa trong Weka 3.8.6. Đầu vào là `review_text`, `verified_purchase` và `text_length`. Nhãn đích gồm `Positive` (từ 4 sao) và `NonPositive` (tối đa 3 sao). Cấu hình mặc định dùng `confidenceFactor=0.25` và `minNumObj=2`.

`StringToWordVector` chuyển chữ về dạng thường, bỏ từ dừng tiếng Anh theo danh sách Rainbow và tính TF-IDF. Pipeline đặt `wordsToKeep=1500` cho từ vựng chung và bỏ từ xuất hiện dưới 5 lần. `InfoGainAttributeEval` và `Ranker` giữ tối đa 400 thuộc tính từ cả các đặc trưng văn bản và hai thuộc tính có sẵn. `ClassBalancer` tùy chọn cân bằng tổng trọng số giữa các lớp trên tập huấn luyện. Mặc định bước này tắt.

J48 và các bước tiền xử lý nằm cùng trong `FilteredClassifier`. Mỗi lần huấn luyện hoặc mỗi fold tự xây từ vựng, tính IDF và chọn thuộc tính trên phần train của lần đó. Khi dự đoán, model dùng lại các biến đổi đã học. File `DECISIONTREE` lưu cả cây và pipeline để dự đoán trên ARFF theo cùng schema.

Fixture kiểm tra hành vi của pipeline và khả năng tái tạo dự đoán khi nạp model. Các bước đo EXP-02, chọn tham số EXP-03 và ablation EXP-06 dùng dữ liệu thật khi nhóm tích hợp phần đánh giá.
