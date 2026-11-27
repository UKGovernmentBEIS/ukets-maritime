import { inject } from '@angular/core';

import { RequestTaskStore } from '@netz/common/store';

import { TaskItemStatus } from '@requests/common';
import { aerCommonQuery } from '@requests/common/aer/+state';
import { AER_VERIFICATION_SUBMIT_ROUTE_PREFIX } from '@requests/common/aer/aer.constants';
import { getAerVerificationAssessmentsAndFindingsSections } from '@requests/common/aer/helpers';

export function getCanSubmitAerVerification(): boolean {
  const store = inject(RequestTaskStore);
  const sectionsCompleted = store.select(aerCommonQuery.selectVerificationSectionsCompleted)();
  const aer = store.select(aerCommonQuery.selectAer)();

  const subtaskNames = getAerVerificationAssessmentsAndFindingsSections(
    AER_VERIFICATION_SUBMIT_ROUTE_PREFIX,
    sectionsCompleted,
    aer,
  )
    .map((section) => section.tasks)
    .reduce((acc, tasks) => [...acc, ...tasks], [])
    .map((task) => task.name);

  return subtaskNames.every((subtask) => sectionsCompleted?.[subtask] === TaskItemStatus.COMPLETED);
}
