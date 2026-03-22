<script>
import { initWebSocket, closeWebSocket } from '@/utils/websocket'

export default {
  onLaunch() {
    console.log('App Launch')
    initWebSocket()
  },
  onShow() {
    console.log('App Show')
  },
  onHide() {
    console.log('App Hide')
  },
  onUnload() {
    closeWebSocket()
  }
}
</script>

<style lang="scss">
page {
  background-color: $uni-bg-color-page;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.container {
  padding: 24rpx;
}

// 通用布局样式
.flex {
  display: flex;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.flex-column {
  display: flex;
  flex-direction: column;
}

// 文字颜色
.text-primary {
  color: $uni-color-primary;
}

.text-success {
  color: $uni-color-success;
}

.text-warning {
  color: $uni-color-warning;
}

.text-danger {
  color: $uni-color-error;
}

.text-muted {
  color: $uni-text-color-grey;
}

.text-secondary {
  color: $uni-text-color-secondary;
}

// 卡片样式 - 升级版
.card {
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 
    0 2rpx 8rpx rgba(0, 0, 0, 0.04),
    0 8rpx 24rpx rgba(0, 0, 0, 0.06);
  position: relative;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  
  &:active {
    transform: scale(0.995);
    box-shadow: 
      0 2rpx 4rpx rgba(0, 0, 0, 0.04),
      0 4rpx 12rpx rgba(0, 0, 0, 0.04);
  }
}

// 带左侧装饰条的卡片
.card-decorated {
  border-left: 6rpx solid $uni-color-primary;
}

// 按钮样式 - 升级版
.btn-primary {
  background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
  color: #fff;
  border: none;
  border-radius: $uni-border-radius-base;
  padding: 24rpx 48rpx;
  font-size: 28rpx;
  font-weight: 600;
  box-shadow: 0 8rpx 20rpx rgba(91, 107, 224, 0.3);
  transition: all 0.2s ease;
  
  &:active {
    transform: scale(0.98);
    box-shadow: 0 4rpx 12rpx rgba(91, 107, 224, 0.2);
  }
  
  &::after {
    border: none;
  }
}

// 次要按钮
.btn-secondary {
  background: $uni-bg-color;
  color: $uni-text-color-secondary;
  border: 2rpx solid $uni-border-color;
  border-radius: $uni-border-radius-base;
  padding: 24rpx 48rpx;
  font-size: 28rpx;
  font-weight: 500;
  transition: all 0.2s ease;
  
  &:active {
    background: $uni-bg-color-grey;
  }
  
  &::after {
    border: none;
  }
}

// 文字按钮
.btn-text {
  background: transparent;
  color: $uni-color-primary;
  border: none;
  padding: 16rpx 24rpx;
  font-size: 28rpx;
  font-weight: 500;
  
  &:active {
    opacity: 0.7;
  }
  
  &::after {
    border: none;
  }
}

// 空状态 - 升级版
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 60rpx;
  
  .empty-icon {
    width: 200rpx;
    height: 200rpx;
    background: linear-gradient(135deg, rgba(91, 107, 224, 0.1) 0%, rgba(139, 92, 246, 0.1) 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 80rpx;
    margin-bottom: 32rpx;
  }

  .empty-text {
    font-size: 30rpx;
    color: $uni-text-color-secondary;
    margin-bottom: 32rpx;
  }
  
  .empty-desc {
    font-size: 26rpx;
    color: $uni-text-color-grey;
    margin-bottom: 40rpx;
  }
}

// 状态标签
.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  font-weight: 500;
  
  &.success {
    background: linear-gradient(135deg, rgba(0, 196, 140, 0.15) 0%, rgba(0, 217, 165, 0.15) 100%);
    color: $uni-color-success;
  }
  
  &.warning {
    background: rgba(255, 152, 0, 0.12);
    color: $uni-color-warning;
  }
  
  &.error {
    background: rgba(255, 107, 107, 0.12);
    color: $uni-color-error;
  }
  
  &.info {
    background: rgba(59, 130, 246, 0.12);
    color: $uni-color-info;
  }
  
  &.default {
    background: $uni-bg-color-grey;
    color: $uni-text-color-grey;
  }
}

// 分割线
.divider {
  height: 1rpx;
  background: $uni-border-color-light;
  margin: 24rpx 0;
}

// 列表项
.list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 0;
  border-bottom: 1rpx solid $uni-border-color-light;
  
  &:last-child {
    border-bottom: none;
  }
  
  .list-item-left {
    display: flex;
    align-items: center;
    
    .list-icon {
      width: 72rpx;
      height: 72rpx;
      border-radius: $uni-border-radius-base;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 24rpx;
      font-size: 36rpx;
    }
    
    .list-content {
      .list-title {
        font-size: 30rpx;
        color: $uni-text-color;
        font-weight: 500;
        margin-bottom: 6rpx;
      }
      
      .list-desc {
        font-size: 26rpx;
        color: $uni-text-color-grey;
      }
    }
  }
  
  .list-item-right {
    display: flex;
    align-items: center;
    
    .list-value {
      font-size: 28rpx;
      color: $uni-text-color-secondary;
      margin-right: 12rpx;
    }
    
    .list-arrow {
      font-size: 28rpx;
      color: $uni-text-color-grey;
    }
  }
}

// 价格样式
.price {
  color: $uni-color-error;
  font-weight: 600;
  
  .price-unit {
    font-size: 24rpx;
  }
  
  .price-value {
    font-size: 36rpx;
  }
}

// 渐变背景
.gradient-primary {
  background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
}

// 毛玻璃效果背景
.glass-bg {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20rpx);
}
</style>
