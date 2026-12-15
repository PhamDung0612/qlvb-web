import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import { LichSu, QuyTrinhService, TEN_LOAI_KY } from '../quy-trinh.service';

/** Nhật ký ký số: của tôi hoặc của cả cơ quan, gồm cả lượt thất bại để truy vết. */
@Component({
  selector: 'jhi-lich-su-ky',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './lich-su.html',
  imports: [DatePipe, RouterLink],
})
export default class LichSuKy {
  readonly tenLoaiKy = TEN_LOAI_KY;
  readonly cuaToi = signal(true);
  readonly ds = signal<LichSu[] | null>(null);

  private readonly qt = inject(QuyTrinhService);

  constructor() {
    this.tai(true);
  }

  tai(cuaToi: boolean): void {
    this.cuaToi.set(cuaToi);
    this.ds.set(null);
    this.qt.lichSuKy(cuaToi).subscribe(ds => this.ds.set(ds));
  }
}
