package com.auction.services.auction.scheduling;

import com.auction.services.auction.AuctionService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

public class AuctionFinishJob implements Job {
    @Autowired
    private AuctionService auctionService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        var auctionId = (Long) jobExecutionContext.getJobDetail().getJobDataMap().get("auctionId");
        auctionService.finishAuctionByTime(auctionId);
    }
}
