// env.d.ts
/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

declare module 'sockjs-client' {
  const SockJS: any
  export default SockJS
}

declare module 'stompjs/lib/stomp.js' {
  export interface Client {
    debug?: (...args: any[]) => void
    connect(
      headers: Record<string, any>,
      connectCallback: (frame: any) => void,
      errorCallback?: (error: any) => void
    ): void
    subscribe(destination: string, callback: (message: any) => void): any
    disconnect(callback?: () => void): void
  }

  export const Stomp: {
    over(socket: any): Client
    client(url: string, protocols?: string[]): Client
  }
}
