const sections = [
  { id: "mua-hang", title: "Chính sách mua hàng", items: [
    ["Đặt hàng", "Bạn có thể thêm sản phẩm của nhiều cửa hàng vào một giỏ. Khi thanh toán, hệ thống tách thành một đơn riêng cho mỗi cửa hàng và mỗi đơn có trạng thái xử lý riêng."],
    ["Thanh toán", "Hỗ trợ thanh toán khi nhận hàng (COD) và thanh toán online. Đơn online chưa thanh toán sẽ tự hủy nếu quá hạn thanh toán."],
    ["Tồn kho", "Hàng được giữ cho đơn của bạn khi đặt thành công. Nếu đơn bị hủy hoặc thanh toán thất bại, hàng được nhả lại kho."],
    ["Vận chuyển", "Cửa hàng xác nhận và chuẩn bị hàng, sau đó bàn giao cho đơn vị vận chuyển. Bạn theo dõi tiến độ tại Đơn hàng của tôi."],
  ] },
  { id: "doi-tra", title: "Chính sách đổi trả và hoàn tiền", items: [
    ["Hủy đơn", "Bạn có thể tự hủy đơn khi đơn ở trạng thái Đã xác nhận và chưa giao cho đơn vị vận chuyển."],
    ["Hoàn tiền", "Đơn đã thanh toán online bị hủy sẽ được hoàn lại theo phương thức đã dùng. Đơn COD chưa thu tiền thì không phát sinh hoàn tiền."],
    ["Đổi trả sau khi nhận", "Bạn có thể yêu cầu đổi trả trong 7 ngày kể từ khi nhận hàng nếu sản phẩm lỗi, sai mẫu hoặc không đúng mô tả. Sản phẩm cần còn nguyên tình trạng, kèm bằng chứng hình ảnh hoặc video."],
    ["Liên hệ", "Nhắn tin trực tiếp cho cửa hàng để được hỗ trợ trước. Nếu chưa giải quyết được, nền tảng sẽ xem xét và xử lý khiếu nại."],
  ] },
  { id: "bao-mat", title: "Chính sách bảo mật dữ liệu người dùng", items: [
    ["Dữ liệu chúng tôi thu thập", "Họ tên, email, số điện thoại, địa chỉ nhận hàng, lịch sử đơn hàng, đánh giá và tin nhắn với cửa hàng."],
    ["Mục đích sử dụng", "Chỉ dùng để xác thực tài khoản, xử lý đơn hàng, thanh toán, giao nhận, chăm sóc khách hàng và ngăn chặn gian lận."],
    ["Chia sẻ dữ liệu", "Cửa hàng và đơn vị vận chuyển chỉ nhận thông tin cần thiết để giao đơn của bạn. Chúng tôi không bán dữ liệu cá nhân cho bên thứ ba."],
    ["Bảo vệ dữ liệu", "Mật khẩu được mã hóa một chiều, phiên đăng nhập dùng token có thời hạn và truy cập dữ liệu được phân quyền theo vai trò."],
    ["Quyền của bạn", "Bạn có thể xem và sửa thông tin tại Hồ sơ và địa chỉ, đổi mật khẩu, hoặc yêu cầu xóa tài khoản bằng cách liên hệ quản trị nền tảng."],
  ] },
];

export default function PolicyPage() {
  return <article className="mx-auto grid w-full max-w-4xl gap-8 px-4 py-8 sm:px-6">
    <header className="grid gap-3">
      <h1 className="display-type text-3xl sm:text-4xl">Chính sách ShopHub</h1>
      <p className="text-sm text-muted-foreground">Cập nhật lần cuối: 12/2026</p>
      <nav aria-label="Mục lục chính sách" className="flex flex-wrap gap-2">
        {sections.map((section) => <a key={section.id} href={`#${section.id}`} className="inline-flex min-h-11 items-center rounded-full border bg-card px-4 text-sm font-semibold text-primary transition-colors hover:bg-primary/10">{section.title}</a>)}
      </nav>
    </header>
    {sections.map((section) => <section key={section.id} id={section.id} aria-labelledby={`${section.id}-title`} className="scroll-mt-24 overflow-hidden rounded-xl border bg-card">
      <h2 id={`${section.id}-title`} className="border-b bg-primary/10 px-5 py-3 text-xl font-extrabold text-primary">{section.title}</h2>
      <dl className="divide-y">{section.items.map(([term, text]) => <div key={term} className="grid gap-1 px-5 py-4 sm:grid-cols-[12rem_minmax(0,1fr)] sm:gap-4">
        <dt className="text-sm font-bold">{term}</dt>
        <dd className="text-sm leading-7 text-muted-foreground">{text}</dd>
      </div>)}</dl>
    </section>)}
  </article>;
}
