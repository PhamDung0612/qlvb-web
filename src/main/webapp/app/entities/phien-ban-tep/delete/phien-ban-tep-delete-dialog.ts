import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap/modal';

import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IPhienBanTep } from '../phien-ban-tep.model';
import { PhienBanTepService } from '../service/phien-ban-tep.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './phien-ban-tep-delete-dialog.html',
  imports: [TranslateDirective, FormsModule, FontAwesomeModule, AlertError],
})
export class PhienBanTepDeleteDialog {
  phienBanTep?: IPhienBanTep;

  protected readonly phienBanTepService = inject(PhienBanTepService);
  protected readonly activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.phienBanTepService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
