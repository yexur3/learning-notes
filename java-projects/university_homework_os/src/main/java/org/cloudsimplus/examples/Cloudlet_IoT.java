package org.cloudsimplus.examples;

import org.cloudsimplus.brokers.DatacenterBroker;
import org.cloudsimplus.brokers.DatacenterBrokerAbstract;
import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.cloudlets.CloudletAbstract;
import org.cloudsimplus.cloudlets.CloudletSimple;
import org.cloudsimplus.core.*;
import org.cloudsimplus.datacenters.Datacenter;
import org.cloudsimplus.listeners.CloudletVmEventInfo;
import org.cloudsimplus.listeners.EventListener;
import org.cloudsimplus.resources.ResourceManageable;
import org.cloudsimplus.utilizationmodels.UtilizationModel;
import org.cloudsimplus.vms.Vm;

import java.util.List;

public class Cloudlet_IoT extends CloudletSimple implements Cloudlet{


    public double deadline = 0.0;
    public double arrivalTime = 0.0;
    public int cloudletID = -1;

    public int getCloudletID() {
        return cloudletID;
    }

    public void setCloudletID(int cloudletID) {
        this.cloudletID = cloudletID;
    }



    public Cloudlet_IoT(long length, int pesNumber, UtilizationModel utilizationModel) {
        super(length, pesNumber, utilizationModel);
    }

    public Cloudlet_IoT(long length, int pesNumber) {
        super(length, pesNumber);
    }

    public Cloudlet_IoT(long length, long pesNumber) {
        super(length, pesNumber);
    }

    public Cloudlet_IoT(long id, long length, long pesNumber) {
        super(id, length, pesNumber);
    }

    public void setDeadline(double deadline) {
        this.deadline = deadline;
    }

    public double getDeadline() {
        return deadline;
    }

    public void setArrivalTime(double arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }




    @Override
    public int compareTo(Cloudlet o) {
        return 0;
    }


}
