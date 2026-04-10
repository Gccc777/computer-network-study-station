<template>
  <div class="discussion-component">
    <div class="discussion-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" @click="showNewPost = true">
        <el-icon><Plus /></el-icon> 发起讨论
      </el-button>
    </div>
    
    <div class="discussion-list">
      <el-card 
        v-for="post in discussions" 
        :key="post.id" 
        class="discussion-card" 
        @click="viewPost(post)"
      >
        <div class="post-header">
          <el-avatar :size="36">{{ post.author[0] }}</el-avatar>
          <div class="post-info">
            <span class="author">{{ post.author }}</span>
            <span class="time">{{ post.time }}</span>
          </div>
        </div>
        <h4 class="post-title">{{ post.title }}</h4>
        <p class="post-preview">{{ post.content }}</p>
        <div class="post-stats">
          <span><el-icon><View /></el-icon> {{ post.views }}</span>
          <span><el-icon><ChatDotRound /></el-icon> {{ post.replies }}</span>
        </div>
      </el-card>
      
      <el-empty v-if="discussions.length === 0" description="暂无讨论，快来发起第一个话题吧！" />
    </div>
    
    <!-- 发起讨论对话框 -->
    <el-dialog v-model="showNewPost" title="发起讨论" width="500px">
      <el-form :model="newPost" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="newPost.title" placeholder="请输入讨论标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input 
            v-model="newPost.content" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入讨论内容" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNewPost = false">取消</el-button>
        <el-button type="primary" @click="submitPost">发布</el-button>
      </template>
    </el-dialog>
    
    <!-- 查看讨论详情对话框 -->
    <el-dialog v-model="showPostDetail" :title="currentPost?.title" width="600px">
      <div class="post-detail" v-if="currentPost">
        <div class="post-author">
          <el-avatar :size="40">{{ currentPost.author[0] }}</el-avatar>
          <div>
            <div class="author-name">{{ currentPost.author }}</div>
            <div class="post-time">{{ currentPost.time }}</div>
          </div>
        </div>
        <div class="post-content">{{ currentPost.content }}</div>
        <el-divider />
        <div class="replies-section">
          <h4>回复 ({{ currentPost.replyList?.length || 0 }})</h4>
          <div v-for="reply in currentPost.replyList" :key="reply.id" class="reply-item">
            <el-avatar :size="32">{{ reply.author[0] }}</el-avatar>
            <div class="reply-content">
              <div class="reply-header">
                <span class="reply-author">{{ reply.author }}</span>
                <span class="reply-time">{{ reply.time }}</span>
              </div>
              <p>{{ reply.content }}</p>
            </div>
          </div>
        </div>
        <el-divider />
        <div class="reply-input">
          <el-input 
            v-model="replyContent" 
            type="textarea" 
            :rows="2" 
            placeholder="写下你的回复..." 
          />
          <el-button type="primary" @click="submitReply" style="margin-top: 10px">
            回复
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, View, ChatDotRound } from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    default: '讨论区'
  },
  discussions: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['new-post', 'new-reply', 'view-post'])

const showNewPost = ref(false)
const showPostDetail = ref(false)
const newPost = ref({ title: '', content: '' })
const currentPost = ref(null)
const replyContent = ref('')

const submitPost = () => {
  if (!newPost.value.title || !newPost.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  
  emit('new-post', {
    title: newPost.value.title,
    content: newPost.value.content
  })
  
  showNewPost.value = false
  newPost.value = { title: '', content: '' }
  ElMessage.success('发布成功！')
}

const viewPost = (post) => {
  currentPost.value = post
  post.views++
  showPostDetail.value = true
  emit('view-post', post)
}

const submitReply = () => {
  if (!replyContent.value) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  emit('new-reply', {
    postId: currentPost.value.id,
    content: replyContent.value
  })
  
  if (!currentPost.value.replyList) {
    currentPost.value.replyList = []
  }
  
  currentPost.value.replyList.push({
    id: Date.now(),
    author: '我',
    time: new Date().toLocaleDateString(),
    content: replyContent.value
  })
  
  currentPost.value.replies++
  replyContent.value = ''
  ElMessage.success('回复成功！')
}
</script>

<style lang="scss" scoped>
.discussion-component {
  .discussion-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin: 0;
      font-size: 18px;
      color: #333;
    }
  }
  
  .discussion-list {
    .discussion-card {
      margin-bottom: 12px;
      cursor: pointer;
      transition: box-shadow 0.3s;
      
      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .post-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        
        .post-info {
          .author {
            font-weight: 500;
            color: #333;
          }
          
          .time {
            font-size: 12px;
            color: #999;
            margin-left: 8px;
          }
        }
      }
      
      .post-title {
        margin: 0 0 8px;
        font-size: 16px;
        color: #333;
      }
      
      .post-preview {
        color: #666;
        font-size: 14px;
        margin: 0 0 12px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .post-stats {
        display: flex;
        gap: 16px;
        font-size: 13px;
        color: #999;
        
        span {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }
  }
  
  .post-detail {
    .post-author {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 16px;
      
      .author-name {
        font-weight: 500;
        color: #333;
      }
      
      .post-time {
        font-size: 12px;
        color: #999;
      }
    }
    
    .post-content {
      line-height: 1.8;
      color: #333;
    }
    
    .replies-section {
      h4 {
        margin: 0 0 16px;
        font-size: 16px;
        color: #333;
      }
      
      .reply-item {
        display: flex;
        gap: 12px;
        margin-bottom: 16px;
        
        .reply-content {
          flex: 1;
          
          .reply-header {
            margin-bottom: 4px;
            
            .reply-author {
              font-weight: 500;
              color: #333;
            }
            
            .reply-time {
              font-size: 12px;
              color: #999;
              margin-left: 8px;
            }
          }
          
          p {
            margin: 0;
            color: #666;
            line-height: 1.6;
          }
        }
      }
    }
    
    .reply-input {
      margin-top: 16px;
    }
  }
}
</style>
