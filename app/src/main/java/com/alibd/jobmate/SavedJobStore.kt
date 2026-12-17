package com.alibd.jobmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedJobRecord(val id:String,val title:String,val organization:String,val url:String,val applyUrl:String,val deadline:Long?)
data class ApplicationRecord(val id:String,val title:String,val organization:String,val appliedDate:Long,val status:String)

object SavedJobStore {
    private const val PREFS="job_mate_saved_data"
    private const val SAVED="saved_jobs"
    private const val APPLICATIONS="my_applications"
    private fun read(c:Context,key:String)=try { JSONArray(c.getSharedPreferences(PREFS,0).getString(key,"[]")) } catch(_:Exception){JSONArray()}
    private fun write(c:Context,key:String,a:JSONArray){c.getSharedPreferences(PREFS,0).edit().putString(key,a.toString()).apply()}

    fun saved(c:Context):List<SavedJobRecord>{
        val a=read(c,SAVED)
        return (0 until a.length()).mapNotNull { i -> val o=a.optJSONObject(i)?:return@mapNotNull null
            SavedJobRecord(o.optString("id"),o.optString("title"),o.optString("organization"),o.optString("url"),o.optString("applyUrl"),if(o.isNull("deadline")) null else o.optLong("deadline"))
        }
    }
    fun isSaved(c:Context,id:String)=saved(c).any{it.id==id}
    fun toggle(c:Context,j:LiveJob):Boolean{
        val items=saved(c).toMutableList()
        if(items.any{it.id==j.url}){persistSaved(c,items.filterNot{it.id==j.url});return false}
        items.add(0,SavedJobRecord(j.url,j.title,j.organization,j.url,j.applyUrl,j.endDate));persistSaved(c,items);return true
    }
    fun removeSaved(c:Context,id:String){persistSaved(c,saved(c).filterNot{it.id==id})}
    private fun persistSaved(c:Context,items:List<SavedJobRecord>){
        val a=JSONArray();items.forEach{a.put(JSONObject().put("id",it.id).put("title",it.title).put("organization",it.organization).put("url",it.url).put("applyUrl",it.applyUrl).put("deadline",it.deadline?:JSONObject.NULL))}
        write(c,SAVED,a)
    }
    fun applications(c:Context):List<ApplicationRecord>{
        val a=read(c,APPLICATIONS)
        return (0 until a.length()).mapNotNull{i->val o=a.optJSONObject(i)?:return@mapNotNull null
            ApplicationRecord(o.optString("id"),o.optString("title"),o.optString("organization"),o.optLong("appliedDate"),o.optString("status","আবেদন করা হয়েছে"))
        }.sortedByDescending{it.appliedDate}
    }
    fun addApplication(c:Context,title:String,organization:String,status:String="আবেদন করা হয়েছে"){
        if(title.isBlank())return
        val items=applications(c).toMutableList()
        items.add(0,ApplicationRecord(java.util.UUID.randomUUID().toString(),title.trim(),organization.trim(),System.currentTimeMillis(),status))
        val a=JSONArray();items.forEach{a.put(JSONObject().put("id",it.id).put("title",it.title).put("organization",it.organization).put("appliedDate",it.appliedDate).put("status",it.status))}
        write(c,APPLICATIONS,a)
    }
    fun removeApplication(c:Context,id:String){
        val a=JSONArray();applications(c).filterNot{it.id==id}.forEach{a.put(JSONObject().put("id",it.id).put("title",it.title).put("organization",it.organization).put("appliedDate",it.appliedDate).put("status",it.status))}
        write(c,APPLICATIONS,a)
    }
}