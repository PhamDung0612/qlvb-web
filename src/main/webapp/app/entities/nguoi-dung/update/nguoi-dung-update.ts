import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IChucVu } from 'app/entities/chuc-vu/chuc-vu.model';
import { ChucVuService } from 'app/entities/chuc-vu/service/chuc-vu.service';
import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { INguoiDung } from '../nguoi-dung.model';
import { NguoiDungService } from '../service/nguoi-dung.service';

import { NguoiDungFormGroup, NguoiDungFormService } from './nguoi-dung-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-nguoi-dung-update',
  templateUrl: './nguoi-dung-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class NguoiDungUpdate implements OnInit {
  readonly isSaving = signal(false);
  nguoiDung: INguoiDung | null = null;

  usersSharedCollection = signal<IUser[]>([]);
  donVisSharedCollection = signal<IDonVi[]>([]);
  chucVusSharedCollection = signal<IChucVu[]>([]);

  protected nguoiDungService = inject(NguoiDungService);
  protected nguoiDungFormService = inject(NguoiDungFormService);
  protected userService = inject(UserService);
  protected donViService = inject(DonViService);
  protected chucVuService = inject(ChucVuService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: NguoiDungFormGroup = this.nguoiDungFormService.createNguoiDungFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareDonVi = (o1: IDonVi | null, o2: IDonVi | null): boolean => this.donViService.compareDonVi(o1, o2);

  compareChucVu = (o1: IChucVu | null, o2: IChucVu | null): boolean => this.chucVuService.compareChucVu(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ nguoiDung }) => {
      this.nguoiDung = nguoiDung;
      if (nguoiDung) {
        this.updateForm(nguoiDung);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const nguoiDung = this.nguoiDungFormService.getNguoiDung(this.editForm);
    if (nguoiDung.id === null) {
      this.subscribeToSaveResponse(this.nguoiDungService.create(nguoiDung));
    } else {
      this.subscribeToSaveResponse(this.nguoiDungService.update(nguoiDung));
    }
  }

  protected subscribeToSaveResponse(result: Observable<INguoiDung | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(nguoiDung: INguoiDung): void {
    this.nguoiDung = nguoiDung;
    this.nguoiDungFormService.resetForm(this.editForm, nguoiDung);

    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, nguoiDung.user));
    this.donVisSharedCollection.update(donVis => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, nguoiDung.donVi));
    this.chucVusSharedCollection.update(chucVus => this.chucVuService.addChucVuToCollectionIfMissing<IChucVu>(chucVus, nguoiDung.chucVu));
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.nguoiDung?.user)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));

    this.donViService
      .query()
      .pipe(map((res: HttpResponse<IDonVi[]>) => res.body ?? []))
      .pipe(map((donVis: IDonVi[]) => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, this.nguoiDung?.donVi)))
      .subscribe((donVis: IDonVi[]) => this.donVisSharedCollection.set(donVis));

    this.chucVuService
      .query()
      .pipe(map((res: HttpResponse<IChucVu[]>) => res.body ?? []))
      .pipe(map((chucVus: IChucVu[]) => this.chucVuService.addChucVuToCollectionIfMissing<IChucVu>(chucVus, this.nguoiDung?.chucVu)))
      .subscribe((chucVus: IChucVu[]) => this.chucVusSharedCollection.set(chucVus));
  }
}
