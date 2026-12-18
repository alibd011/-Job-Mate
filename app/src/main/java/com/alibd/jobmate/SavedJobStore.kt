package com.alibd.jobmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedJobRecord(val id:String,val title:String,val organization:String,val url:String,val applyUrl:String,val deadline:Long?)
data class ApplicationRecord(
    val id:String,
    val title:String,
    val organization:String,
    val appliedDate:Long,
    val status:String,
    val position:String = "",
    val userId:String = "",
    val encryptedPassword:String = "",
    val applicationId:String = "",
    val mobile:String = "",
    val encryptedCloudCredentials:String = ""
)

object SavedJobStore {
    private const val PREFS="job_mate_saved_data"
    private const val SAVED="saved_jobs"
    private const val APPLICATIONS="my_applications"
    private fun read(c:Context,key:String)=try { JSONArray(c.getSharedPreferences(PREFS,0).getString(key,"[]")) } catch(_:Exception){JSONArray()}
    private fun write(c:Context,key:String,a:JSONArray){c.getSharedPreferences(PREFS,0).edit().putString(key,a.toString()).apply()}
    private fun decodeLocalUserId(c:Context, stored:String):String =
        if (stored.contains(":")) ApplicationCredentialCrypto.decrypt(c, stored) else stored

    fun saved(c:Context):List<SavedJobRecord>{
        val a=read(c,SAVED)
        return (0 until a.length()).mapNotNull { i -> val o=a.optJSONObject(i)?:return@mapNotNull null
            SavedJobRecord(o.optString("id"),o.optString("title"),o.optString("organization"),o.optString("url"),o.optString("applyUrl"),if(o.isNull("deadline")) null else o.optLong("deadline"))
        }
    }
    fun isSaved(c:Context,id:String)=saved(c).any{it.id==id}
    fun toggle(c:Context,j:LiveJob):Boolean{
        val items=saved(c).toMutableList()
        if(items.any{it.id==j.url}){persistSaved(c,items.filterNot{it.id==j.url});TeletalkCloudSync.deleteSavedJob(j.url);return false}
        items.add(0,SavedJobRecord(j.url,j.title,j.organization,j.url,j.applyUrl,j.endDate));persistSaved(c,items);return true
    }
    fun removeSaved(c:Context,id:String){
        persistSaved(c,saved(c).filterNot{it.id==id})
        TeletalkCloudSync.deleteSavedJob(id)
    }
    private fun persistSaved(c:Context,items:List<SavedJobRecord>,syncCloud:Boolean=true){
        val a=JSONArray()
        items.forEach { job ->
            a.put(JSONObject().put("id",job.id).put("title",job.title).put("organization",job.organization)
                .put("url",job.url).put("applyUrl",job.applyUrl).put("deadline",job.deadline?:JSONObject.NULL))
            if(syncCloud) TeletalkCloudSync.syncSavedJob(job)
        }
        write(c,SAVED,a)
        if(syncCloud) BackupScheduler.enqueueNow(c)
    }

    fun mergeCloudSavedJobs(c:Context,cloud:List<SavedJobRecord>){
        if(cloud.isEmpty()) return
        val merged=saved(c).associateBy{it.id}.toMutableMap()
        cloud.forEach { remote -> if(!merged.containsKey(remote.id)) merged[remote.id]=remote }
        persistSaved(c,merged.values.toList(),syncCloud=false)
    }
    fun applications(c:Context):List<ApplicationRecord>{
        val a=read(c,APPLICATIONS)
        return (0 until a.length()).mapNotNull{i->val o=a.optJSONObject(i)?:return@mapNotNull null
            ApplicationRecord(
                o.optString("id"),o.optString("title"),o.optString("organization"),o.optLong("appliedDate"),
                o.optString("status","আবেদন করা হয়েছে"),o.optString("position"),decodeLocalUserId(c,o.optString("userId")),
                o.optString("encryptedPassword"),o.optString("applicationId"),o.optString("mobile"),o.optString("encryptedCloudCredentials")
            )
        }.sortedByDescending{it.appliedDate}
    }
    fun addApplication(
        c:Context,
        title:String,
        organization:String,
        status:String="আবেদন করা হয়েছে",
        position:String="",
        userId:String="",
        password:String="",
        applicationId:String="",
        mobile:String="",
        appliedDate:Long=System.currentTimeMillis(),
        recoveryPassphrase:String=""
    ){
        if(title.isBlank())return
        val items=applications(c).toMutableList()
        items.add(0,ApplicationRecord(
            java.util.UUID.randomUUID().toString(),title.trim(),organization.trim(),appliedDate,status,
            position.trim(),userId.trim(),ApplicationCredentialCrypto.encrypt(c,password),applicationId.trim(),mobile.trim(),
            if (userId.isNotBlank() || password.isNotBlank()) TeletalkCloudSync.encryptCredentials(userId.trim(), password, recoveryPassphrase) else ""
        ))
        writeApplications(c,items)
    }
    fun updateApplication(c:Context,id:String,title:String,organization:String,status:String,position:String,userId:String,password:String,applicationId:String,mobile:String,appliedDate:Long,recoveryPassphrase:String=""){
        val items=applications(c).map { old ->
            if(old.id!=id) old else old.copy(
                title=title.trim(),organization=organization.trim(),status=status,position=position.trim(),
                userId=userId.trim(),
                encryptedPassword=if(password.isBlank()) old.encryptedPassword else ApplicationCredentialCrypto.encrypt(c,password),
                encryptedCloudCredentials=if (userId.isNotBlank() || password.isNotBlank()) {
                    val clearPassword = if (password.isBlank()) {
                        if (old.encryptedCloudCredentials.isNotBlank()) {
                            TeletalkCloudSync.decryptCredentials(old.encryptedCloudCredentials, recoveryPassphrase).second
                        } else ApplicationCredentialCrypto.decrypt(c, old.encryptedPassword)
                    } else password
                    TeletalkCloudSync.encryptCredentials(userId.trim(), clearPassword, recoveryPassphrase)
                } else old.encryptedCloudCredentials,
                applicationId=applicationId.trim(),mobile=mobile.trim(),appliedDate=appliedDate
            )
        }
        writeApplications(c,items)
    }
    private fun writeApplications(c:Context,items:List<ApplicationRecord>){
        val a=JSONArray()
        items.forEach{
            a.put(JSONObject().put("id",it.id).put("title",it.title).put("organization",it.organization)
                .put("appliedDate",it.appliedDate).put("status",it.status).put("position",it.position)
                .put("userId",ApplicationCredentialCrypto.encrypt(c,it.userId)).put("encryptedPassword",it.encryptedPassword)
                .put("encryptedCloudCredentials",it.encryptedCloudCredentials)
                .put("applicationId",it.applicationId).put("mobile",it.mobile))
        }
        write(c,APPLICATIONS,a)
        items.forEach { TeletalkCloudSync.syncApplication(c, it) }
        BackupScheduler.enqueueNow(c)
    }
    fun mergeCloudApplications(c:Context, cloud:List<ApplicationRecord>) {
        if (cloud.isEmpty()) return
        val local = applications(c).associateBy { it.id }.toMutableMap()
        cloud.forEach { remote ->
            val old = local[remote.id]
            local[remote.id] = if (old == null) remote else old.copy(
                encryptedCloudCredentials = remote.encryptedCloudCredentials
            )
        }
        writeApplications(c, local.values.sortedByDescending { it.appliedDate })
    }

    fun removeApplication(c:Context,id:String){
        val a=JSONArray();applications(c).filterNot{it.id==id}.forEach{a.put(JSONObject().put("id",it.id).put("title",it.title).put("organization",it.organization).put("appliedDate",it.appliedDate).put("status",it.status).put("position",it.position).put("userId",ApplicationCredentialCrypto.encrypt(c,it.userId)).put("encryptedPassword",it.encryptedPassword).put("encryptedCloudCredentials",it.encryptedCloudCredentials).put("applicationId",it.applicationId).put("mobile",it.mobile))}
        write(c,APPLICATIONS,a)
        TeletalkCloudSync.deleteApplication(c,id)
        BackupScheduler.enqueueNow(c)
    }
}