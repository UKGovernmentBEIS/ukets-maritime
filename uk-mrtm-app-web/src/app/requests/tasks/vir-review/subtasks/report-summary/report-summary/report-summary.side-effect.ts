import { Observable, of } from 'rxjs';
import { produce } from 'immer';

import { SideEffect, SubtaskOperation } from '@netz/common/forms';

import { TaskItemStatus } from '@requests/common';
import { REVIEW_REPORT_SUMMARY_SUBTASK } from '@requests/common/vir';
import { VirReviewTaskPayload } from '@requests/tasks/vir-review/vir-review.types';

export class ReportSummarySideEffect extends SideEffect {
  override step = undefined;
  override subtask = REVIEW_REPORT_SUMMARY_SUBTASK;
  override on: SubtaskOperation[] = ['SUBMIT_SUBTASK'];

  override apply(currentPayload: VirReviewTaskPayload): Observable<VirReviewTaskPayload> {
    return of(
      produce(currentPayload, (payload) => {
        payload.sectionsCompleted[this.subtask] = TaskItemStatus.COMPLETED;
      }),
    );
  }
}
