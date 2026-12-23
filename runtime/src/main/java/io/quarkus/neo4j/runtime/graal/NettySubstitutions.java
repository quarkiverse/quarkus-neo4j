package io.quarkus.neo4j.runtime.graal;

import org.neo4j.bolt.connection.netty.impl.async.connection.NettyTransport;

import com.oracle.svm.core.annotate.Alias;
import com.oracle.svm.core.annotate.Substitute;
import com.oracle.svm.core.annotate.TargetClass;

import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.local.LocalEventLoopGroup;

final class NettySubstitutions {

    private NettySubstitutions() {
    }

    static UnsupportedOperationException unsupported(Object transport) {
        return new UnsupportedOperationException(
                "Netty transport " + transport + " is not supported by the Neo4j driver in native mode, use nio instead");
    }

    @TargetClass(className = "org.neo4j.bolt.connection.netty.impl.async.connection.EventLoopGroupFactory")
    static final class Target_org_neo4j_bolt_connection_netty_impl_async_connection_EventLoopGroupFactory {

        @Alias
        private NettyTransport nettyTransport;

        @SuppressWarnings({ "deprecation", "DataFlowIssue" })
        @Substitute
        public EventLoopGroup newEventLoopGroup(int eventLoopThreads) {
            NettyTransport.Type type = nettyTransport.type();
            if (type == NettyTransport.Type.NIO) {
                return (EventLoopGroup) (Object) new Target_org_neo4j_bolt_connection_netty_impl_async_connection_EventLoopGroupFactory_DriverEventLoopGroup(
                        this, eventLoopThreads);
            } else if (type == NettyTransport.Type.LOCAL) {
                return new LocalEventLoopGroup(eventLoopThreads);
            }
            throw NettySubstitutions.unsupported(type);
        }
    }

    @TargetClass(className = "org.neo4j.bolt.connection.netty.impl.async.connection.EventLoopGroupFactory", innerClass = "DriverEventLoopGroup")
    static final class Target_org_neo4j_bolt_connection_netty_impl_async_connection_EventLoopGroupFactory_DriverEventLoopGroup {

        @Alias
        Target_org_neo4j_bolt_connection_netty_impl_async_connection_EventLoopGroupFactory_DriverEventLoopGroup(
                Target_org_neo4j_bolt_connection_netty_impl_async_connection_EventLoopGroupFactory factory, int nThreads) {
        }
    }

    @TargetClass(className = "org.neo4j.bolt.connection.netty.impl.async.connection.NettyTransport", innerClass = "EpollNettyTransport")
    static final class Target_org_neo4j_bolt_connection_netty_impl_async_connection_NettyTransport_EpollNettyTransport {

        @Substitute
        static boolean isEpollAvailable() {
            return false;
        }

        @Substitute
        public Class<? extends Channel> channelClass(String scheme) {
            throw NettySubstitutions.unsupported(NettyTransport.Type.EPOLL);
        }

        @Substitute
        public boolean fastOpenAvailable() {
            return false;
        }
    }

    @TargetClass(className = "org.neo4j.bolt.connection.netty.impl.async.connection.NettyTransport", innerClass = "IoUringNettyTransport")
    static final class Target_org_neo4j_bolt_connection_netty_impl_async_connection_NettyTransport_IoUringNettyTransport {

        @Substitute
        static boolean isIoUringAvailable() {
            return false;
        }

        @Substitute
        public Class<? extends Channel> channelClass(String scheme) {
            throw NettySubstitutions.unsupported(NettyTransport.Type.IO_URING);
        }

        @Substitute
        public boolean fastOpenAvailable() {
            return false;
        }
    }

    @TargetClass(className = "org.neo4j.bolt.connection.netty.impl.async.connection.NettyTransport", innerClass = "KQueueNettyTransport")
    static final class Target_org_neo4j_bolt_connection_netty_impl_async_connection_NettyTransport_KQueueNettyTransport {

        @Substitute
        static boolean isKQueueAvailable() {
            return false;
        }

        @Substitute
        public Class<? extends Channel> channelClass(String scheme) {
            throw NettySubstitutions.unsupported(NettyTransport.Type.KQUEUE);
        }

        @Substitute
        public boolean fastOpenAvailable() {
            return false;
        }
    }

}
