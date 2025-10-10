# Microservices là gì?
---
# 🇻🇳 Microservices là gì? (Tiếng Việt)

Microservices là phong cách kiến trúc trong đó hệ thống được chia thành nhiều dịch vụ nhỏ, độc lập, mỗi dịch vụ tập trung vào một năng lực nghiệp vụ cụ thể. Mỗi service có vòng đời triển khai riêng, giao tiếp phổ biến qua HTTP/gRPC hoặc messaging, và có dữ liệu cùng hạ tầng tự quản.

## Lợi ích
- Tăng tốc độ phát triển: team có thể làm việc độc lập, triển khai riêng lẻ.
- Khả năng mở rộng: scale theo chiều ngang cho service nóng, tối ưu chi phí.
- Độ bền và cô lập lỗi: sự cố giới hạn trong phạm vi service.
- Linh hoạt công nghệ: chọn tech-stack phù hợp từng bài toán.

## Đánh đổi
- Độ phức tạp vận hành tăng: CI/CD, quan sát (logging/metrics/tracing), service discovery.
- Quản lý dữ liệu phân tán: nhất quán, giao dịch phân tán, schema evolution.
- Độ trễ mạng và độ tin cậy liên dịch vụ: cần retry, circuit-breaker, backoff.
- Chi phí hạ tầng và giám sát cao hơn so với monolith nhỏ.

## Khi nào nên dùng
- Miền nghiệp vụ đủ lớn, tách được bounded contexts rõ ràng.
- Nhu cầu scale độc lập giữa các phần của hệ thống.
- Tổ chức có năng lực DevOps/Cloud và công cụ quan sát đầy đủ.

---
Tài liệu đi kèm:
- `checklist.md`: Checklist đánh giá hệ thống từ cơ bản đến nâng cao
- `architecture.mmd`: Sơ đồ kiến trúc Mermaid cho các service: auth, users, departments, chat, timekeeping, global config

Microservices là phong cách kiến trúc trong đó hệ thống được chia thành nhiều dịch vụ nhỏ, độc lập, mỗi dịch vụ tập trung vào một năng lực nghiệp vụ cụ thể. Mỗi service có vòng đời triển khai riêng, giao tiếp phổ biến qua HTTP/gRPC hoặc messaging, và có dữ liệu cùng hạ tầng tự quản.

## Lợi ích
- Tăng tốc độ phát triển: team có thể làm việc độc lập, triển khai riêng lẻ.
- Khả năng mở rộng: scale theo chiều ngang cho service nóng, tối ưu chi phí.
- Độ bền và cô lập lỗi: sự cố giới hạn trong phạm vi service.
- Linh hoạt công nghệ: chọn tech-stack phù hợp từng bài toán.

## Đánh đổi
- Độ phức tạp vận hành tăng: CI/CD, quan sát (logging/metrics/tracing), service discovery.
- Quản lý dữ liệu phân tán: nhất quán, giao dịch phân tán, schema evolution.
- Độ trễ mạng và độ tin cậy liên dịch vụ: cần retry, circuit-breaker, backoff.
- Chi phí hạ tầng và giám sát cao hơn so với monolith nhỏ.

## Khi nào nên dùng
- Miền nghiệp vụ đủ lớn, tách được bounded contexts rõ ràng.
- Nhu cầu scale độc lập giữa các phần của hệ thống.
- Tổ chức có năng lực DevOps/Cloud và công cụ quan sát đầy đủ.

---
Tài liệu đi kèm:
- `checklist.md`: Checklist đánh giá hệ thống từ cơ bản đến nâng cao
- `architecture.mmd`: Sơ đồ kiến trúc Mermaid cho các service: auth, users, departments, chat, timekeeping, global config