import { ChangeDetectionStrategy, Component, OnDestroy, computed, inject } from '@angular/core';

import { NgbAlert } from '@ng-bootstrap/ng-bootstrap/alert';

import { AlertModel, AlertService } from 'app/core/util/alert.service';

@Component({
  selector: 'jhi-alert',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './alert.html',
  imports: [NgbAlert],
})
export class Alert implements OnDestroy {
  private readonly alertService = inject(AlertService);
  /** Danh sách thông báo của AlertService; đọc thayDoi để vẽ lại khi thêm / đóng / hết giờ. */
  readonly alerts = computed(() => {
    this.alertService.thayDoi();
    return [...this.alertService.get()];
  });

  setClasses(alert: AlertModel): Record<string, boolean> {
    const classes = { 'jhi-toast': Boolean(alert.toast) };
    if (alert.position) {
      return { ...classes, [alert.position]: true };
    }
    return classes;
  }

  ngOnDestroy(): void {
    this.alertService.clear();
  }

  close(alert: AlertModel): void {
    alert.close?.(this.alertService.get());
  }
}
