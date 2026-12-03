-- Dữ liệu mẫu. Khi chấm, bộ chấm dùng bộ dữ liệu khác cùng cấu trúc.
-- Ngày giờ tính tương đối so với lúc ứng dụng khởi động (DATEADD ... CURRENT_DATE).
INSERT INTO books (title, author, genre, published_year, total_copies, available_copies) VALUES
  ('Mắt Biếc', 'Nguyễn Nhật Ánh', 'NOVEL', 1990, 5, 3),
  ('Sherlock Holmes Toàn Tập', 'Arthur Conan Doyle', 'DETECTIVE', 1892, 4, 2),
  ('Lược Sử Thời Gian', 'Stephen Hawking', 'SCIENCE', 1988, 3, 3),
  ('Đại Việt Sử Ký Toàn Thư', 'Ngô Sĩ Liên', 'HISTORY', 1697, 2, 1),
  ('Dế Mèn Phiêu Lưu Ký', 'Tô Hoài', 'CHILDREN', 1941, 6, 6),
  ('Án Mạng Trên Chuyến Tàu Tốc Hành', 'Agatha Christie', 'DETECTIVE', 1934, 3, 0),
  ('Vũ Trụ Trong Vỏ Hạt Dẻ', 'Stephen Hawking', 'SCIENCE', 2001, 2, 2),
  ('Cho Tôi Xin Một Vé Đi Tuổi Thơ', 'Nguyễn Nhật Ánh', 'NOVEL', 2008, 4, 4);

INSERT INTO loans (book_id, reader_email, borrowed_at, due_date, returned_at, renew_count) VALUES
  (1, 'an.nguyen@example.com', DATEADD(DAY, -5, CURRENT_DATE), DATEADD(DAY, 9, CURRENT_DATE), NULL, 0),
  (2, 'an.nguyen@example.com', DATEADD(DAY, -20, CURRENT_DATE), DATEADD(DAY, -6, CURRENT_DATE), NULL, 0),
  (4, 'binh.tran@example.com', DATEADD(DAY, -30, CURRENT_DATE), DATEADD(DAY, -16, CURRENT_DATE), DATEADD(DAY, -12, CURRENT_DATE), 1),
  (6, 'binh.tran@example.com', DATEADD(DAY, -3, CURRENT_DATE), DATEADD(DAY, 11, CURRENT_DATE), NULL, 0);
