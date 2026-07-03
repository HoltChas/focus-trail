import { Video } from "@remotion/media";
import { AbsoluteFill, staticFile } from "remotion";

export const FocusTrailPromo = () => {
  return (
    <AbsoluteFill style={styles.root}>
      <Video
        src={staticFile("recordings/focus-trail-demo-clean.mp4")}
        muted
        objectFit="cover"
        style={styles.recording}
      />
    </AbsoluteFill>
  );
};

const styles: Record<string, React.CSSProperties> = {
  root: {
    background: "#000",
  },
  recording: {
    width: "100%",
    height: "100%",
  },
};
