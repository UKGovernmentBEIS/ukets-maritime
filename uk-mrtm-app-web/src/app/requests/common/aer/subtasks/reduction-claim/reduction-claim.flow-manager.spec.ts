import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter, Router } from '@angular/router';

import { firstValueFrom } from 'rxjs';

import { ReductionClaimFlowManager } from '@requests/common/aer/subtasks/reduction-claim/reduction-claim.flow-manager';
import { ReductionClaimWizardStep } from '@requests/common/aer/subtasks/reduction-claim/reduction-claim.helpers';

describe('ReductionClaimFlowManager', () => {
  const route = {} as ActivatedRoute;
  let flowManager: ReductionClaimFlowManager;
  let navigateSpy: ReturnType<typeof vi.spyOn>;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([]), ReductionClaimFlowManager] });
    flowManager = TestBed.inject(ReductionClaimFlowManager);
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
  });

  it('should stay on the same list page after deleting a fuel purchase', async () => {
    await expect(
      firstValueFrom(flowManager.nextStep(ReductionClaimWizardStep.DELETE_FUEL_PURCHASE, route)),
    ).resolves.toBe('./');

    expect(navigateSpy).toHaveBeenCalledWith(['./'], { relativeTo: route, queryParamsHandling: 'preserve' });
  });

  it('should keep the default navigation for the other steps', async () => {
    await firstValueFrom(flowManager.nextStep(ReductionClaimWizardStep.FUEL_PURCHASE, route));

    expect(navigateSpy).toHaveBeenCalledWith(['../'], { relativeTo: route });
  });
});
