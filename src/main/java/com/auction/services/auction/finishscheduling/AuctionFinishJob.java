package com.auction.services.auction.finishscheduling;

import com.auction.services.auction.AuctionService;
import lombok.NoArgsConstructor;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

@NoArgsConstructor
public class AuctionFinishJob implements Job {
    @Autowired
    private AuctionService auctionService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        var auctionId = (Long) jobExecutionContext.getJobDetail().getJobDataMap().get("auctionId");
        auctionService.finishAuctionByTime(auctionId);
    }
}
